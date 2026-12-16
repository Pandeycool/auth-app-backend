package com.substring.auth.auth_app_backend.config;

import com.substring.auth.auth_app_backend.entities.Provider;
import com.substring.auth.auth_app_backend.entities.RefreshToken;
import com.substring.auth.auth_app_backend.entities.Role;
import com.substring.auth.auth_app_backend.entities.User;
import com.substring.auth.auth_app_backend.repositories.RefreshTokenRepository;
import com.substring.auth.auth_app_backend.repositories.RoleRepository;
import com.substring.auth.auth_app_backend.repositories.UserRepository;
import com.substring.auth.auth_app_backend.services.Impl.CookieService;
import com.substring.auth.auth_app_backend.services.Impl.JwtService;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.Authentication;
import org.springframework.security.oauth2.client.authentication.OAuth2AuthenticationToken;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.security.web.authentication.AuthenticationSuccessHandler;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.time.Instant;
import java.util.UUID;

@Component
@RequiredArgsConstructor
public class OAuth2SuccessHandler implements AuthenticationSuccessHandler {

    private final UserRepository userRepository;
    private final RefreshTokenRepository refreshTokenRepository;
    private final JwtService jwtService;
    private final CookieService cookieService;
    private final RoleRepository roleRepository;

    @Value("${app.auth.frontend.success-redirect:http://localhost:5173/oauth/success}")
    private String frontEndSuccessUrl;

    @Override
    public void onAuthenticationSuccess(HttpServletRequest request, HttpServletResponse response, Authentication authentication) throws IOException, ServletException {
        OAuth2User oAuth2User = (OAuth2User) authentication.getPrincipal();

        String registrationId = "unknown";
        if (authentication instanceof OAuth2AuthenticationToken token) {
            registrationId = token.getAuthorizedClientRegistrationId();
        }

        String email;
        String name;
        String picture;
        Provider provider;

        switch (registrationId.toLowerCase()) {
            case "google" -> {
                email = oAuth2User.getAttribute("email");
                name = oAuth2User.getAttribute("name");
                picture = oAuth2User.getAttribute("picture");
                provider = Provider.GOOGLE;
            }
            case "github" -> {
                String login = oAuth2User.getAttribute("login");
                String rawEmail = oAuth2User.getAttribute("email");
                String rawName = oAuth2User.getAttribute("name");
                email = (rawEmail != null && !rawEmail.isBlank()) ? rawEmail : login + "@github.local";
                name = (rawName != null && !rawName.isBlank()) ? rawName : login;
                picture = oAuth2User.getAttribute("avatar_url");
                provider = Provider.GITHUB;
            }
            default -> throw new IllegalStateException("Unsupported OAuth2 provider: " + registrationId);
        }

        final String finalEmail = email;
        final String finalName = name;
        final String finalPicture = picture;
        final Provider finalProvider = provider;

        User user = userRepository.findByEmail(finalEmail).orElseGet(() -> {
            User newUser = User.builder()
                    .email(finalEmail)
                    .name(finalName)
                    .image(finalPicture)
                    .enable(true)
                    .provider(finalProvider)
                    .build();
            Role defaultRole = roleRepository.findByName("ROLE_USER")
                    .orElseThrow(() -> new RuntimeException("Default role ROLE_USER not found"));
            newUser.getRoles().add(defaultRole);

            return userRepository.save(newUser);
        });

        // Identify provider ("google" or "github")
//        String registrationId = "unknown";
//        if (authentication instanceof OAuth2AuthenticationToken token) {
//            registrationId = token.getAuthorizedClientRegistrationId();
//        }
//
//        // Extract Google profile attributes
//        String email = oAuth2User.getAttribute("email");
//        String name = oAuth2User.getAttribute("name");
//        String picture = oAuth2User.getAttribute("picture");
//
//        // Find existing user by email OR auto-register new Google user
//        User user = userRepository.findByEmail(email).orElseGet(() -> {
//            User newUser = User.builder()
//                    .email(email)
//                    .name(name)
//                    .image(picture)
//                    .enable(true)
//                    .provider(Provider.GOOGLE)
//                    .build();
//            return userRepository.save(newUser);
//        });

        // Create & save RefreshToken row in MySQL (exact same flow as /login!)
        String jti = UUID.randomUUID().toString();
        RefreshToken refreshTokenOb = RefreshToken.builder()
                .jti(jti)
                .user(user)
                .createdAt(Instant.now())
                .expiresAt(Instant.now().plusSeconds(jwtService.getRefreshTtlSeconds()))
                .revoked(false)
                .build();
        refreshTokenRepository.save(refreshTokenOb);

        // Mint refresh token & attach HttpOnly cookie
        String refreshToken = jwtService.generateRefreshToken(user, refreshTokenOb.getJti());
        cookieService.attachRefreshCookie(response, refreshToken, (int) jwtService.getRefreshTtlSeconds());
        cookieService.addNoStoreHeaders(response);

        // Redirect back to frontend (where frontend calls POST /api/v1/auth/refresh)
        response.sendRedirect(frontEndSuccessUrl);
    }
}

