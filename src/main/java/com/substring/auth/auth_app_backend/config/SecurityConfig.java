package com.substring.auth.auth_app_backend.config;

import com.substring.auth.auth_app_backend.entities.Provider;
import com.substring.auth.auth_app_backend.entities.Role;
import com.substring.auth.auth_app_backend.entities.User;
import com.substring.auth.auth_app_backend.repositories.RoleRepository;
import com.substring.auth.auth_app_backend.repositories.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;

import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.AuthenticationSuccessHandler;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

import java.util.Set;

@Configuration
@EnableWebSecurity

@EnableMethodSecurity(prePostEnabled = true)
@RequiredArgsConstructor
public class SecurityConfig {

    private final JwtAuthenticationFilter jwtAuthenticationFilter;
    private final AuthenticationSuccessHandler successHandler;
    public final RoleRepository roleRepository;

    @Bean
    public SecurityFilterChain  securityFilterChain(HttpSecurity http)
    {

//      http.authorizeHttpRequests(authorizeHttpRequests
//              ->authorizeHttpRequests.
//              requestMatchers("/api/v1/auth/register")
//              .permitAll()
//              .requestMatchers("/api/v1/auth/login")
//              .permitAll()
//              .anyRequest().
//              authenticated() )
//              .httpBasic(Customizer.withDefaults());
        http.csrf(AbstractHttpConfigurer::disable)
                .cors(Customizer.withDefaults())
                .sessionManagement(sm->sm.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .authorizeHttpRequests(authorizereHttpRequests->authorizereHttpRequests
                .requestMatchers("/api/v1/auth/**","/error","/oauth2/**", "/login/oauth2/**")
//                .permitAll()
//                .requestMatchers("/api/v1/auth/login")
                .permitAll()
                .anyRequest()
                .authenticated())
                .oauth2Login(oauth2 -> oauth2
                        .successHandler(successHandler)
                        .failureHandler((request, response, exception) -> {
                            response.setStatus(401);
                            response.getWriter().write("OAuth2 Login Failed: " + exception.getMessage());
                        }))
                .exceptionHandling(ex -> ex
                        .authenticationEntryPoint((request, response, authException) -> {
                            response.setStatus(401);
                            response.setContentType("application/json");
                            response.getWriter().write("{\"message\": \"Unauthorized or token expired\", \"status\": 401}");
                        }))
                .addFilterBefore(jwtAuthenticationFilter, UsernamePasswordAuthenticationFilter.class);

        return http.build();
    }
    @Bean
    public PasswordEncoder passwordEncoder()
    {
        return new BCryptPasswordEncoder();
    }



    @Bean
    public AuthenticationManager authenticationManager(AuthenticationConfiguration configuration)throws Exception{
        return configuration.getAuthenticationManager();
    }

    //for react
    @Bean
    public org.springframework.web.cors.CorsConfigurationSource corsConfigurationSource() {
        var config = new org.springframework.web.cors.CorsConfiguration();
        config.setAllowedOrigins(java.util.List.of("http://localhost:5173"));
        config.setAllowedMethods(java.util.List.of("GET", "POST", "PUT", "DELETE", "OPTIONS"));
        config.setAllowedHeaders(java.util.List.of("*"));
        config.setAllowCredentials(true);

        var source = new org.springframework.web.cors.UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", config);
        return source;
    }




    @Bean
    public CommandLineRunner seedRolesAndAdmin(
            RoleRepository roleRepository,
            UserRepository userRepository,
            PasswordEncoder passwordEncoder,
            @Value("${app.admin.email:}") String adminEmail,
            @Value("${app.admin.password:}") String adminPassword) {
        return args -> {
            Role userRole = roleRepository.findByName("ROLE_USER")
                    .orElseGet(() -> roleRepository.save(Role.builder().name("ROLE_USER").build()));
            Role adminRole = roleRepository.findByName("ROLE_ADMIN")
                    .orElseGet(() -> roleRepository.save(Role.builder().name("ROLE_ADMIN").build()));

            if (!adminEmail.isBlank() && !adminPassword.isBlank()
                    && userRepository.findByEmail(adminEmail).isEmpty()) {
                User admin = User.builder()
                        .email(adminEmail)
                        .name("Super Admin")
                        .password(passwordEncoder.encode(adminPassword))
                        .enable(true)
                        .provider(Provider.LOCAL)
                        .roles(Set.of(userRole, adminRole))
                        .build();
                userRepository.save(admin);
            }
        };
    }

//    public CommandLineRunner seedRolesAndAdmin(
//            RoleRepository roleRepository,
//            UserRepository userRepository,
//            PasswordEncoder passwordEncoder) {
//        return args -> {
//            Role userRole = roleRepository.findByName("ROLE_USER")
//                    .orElseGet(() -> roleRepository.save(Role.builder().name("ROLE_USER").build()));
//            Role adminRole = roleRepository.findByName("ROLE_ADMIN")
//                    .orElseGet(() -> roleRepository.save(Role.builder().name("ROLE_ADMIN").build()));
//
//            if (userRepository.findByEmail("admin@authapp.com").isEmpty()) {
//                User admin = User.builder()
//                        .email("admin@authapp.com")
//                        .name("Super Admin")
//                        .password(passwordEncoder.encode("Admin@123"))
//                        .enable(true)
//                        .provider(Provider.LOCAL)
//                        .roles(Set.of(userRole, adminRole))
//                        .build();
//                userRepository.save(admin);
//            }
//        };
//    }

//    @Bean
//    public UserDetailsService users()
//    {
//        User.UserBuilder userBuilder=User.withDefaultPasswordEncoder();
//        UserDetails user1=userBuilder.username("sourabh").password("abcd").roles("ADMIN").build();
//
//
//    return new InMemoryUserDetailsManager(user1);
//    }


}
