Auth App — Production-Grade Spring Boot Authentication & RBAC Service

A full-stack, stateless authentication and authorization backend built with Spring Boot, Spring Security, JWT (Access + Refresh Token Rotation), OAuth2 (Google & GitHub), and MySQL. Designed to prevent XSS and token-replay attacks while supporting seamless session persistence across a decoupled React (Vite) frontend.

Key Security & Engineering Features

• Dual-Token Architecture (Short-Lived Access + HttpOnly Refresh):
	• Access Token (JWT): Short-lived bearer token sent in the Authorization header and kept strictly in frontend memory (eliminating localStorage XSS exposure).
	• Refresh Token (JWT + DB jti Tracking): Long-lived token stored in a HttpOnly, SameSite cookie and persisted in MySQL by unique jti (JWT ID).
• Refresh Token Rotation & Replay Detection: Every /api/v1/auth/refresh call revokes the old jti in MySQL, issues a fresh access/refresh token pair, and rejects reused tokens.
• Social OAuth2 Login (Google & GitHub): Custom OAuth2 authentication success handler links or provisions social accounts (LOCAL, GOOGLE, GITHUB), mints a database-backed refresh cookie, and redirects cleanly to the frontend (/oauth/success).
• Role-Based Access Control (RBAC): Method-level security (@PreAuthorize) enforcing ROLE_USER and ROLE_ADMIN permissions, backed by an externalized admin bootstrapper (CommandLineRunner).
• Standardized Error Handling: Custom AuthenticationEntryPoint (401 JSON responses) and @RestControllerAdvice global exception handling.

Authentication & Token Rotation Flow




Tech Stack

• Backend: Java, Spring Boot, Spring Security, Spring Data JPA (Hibernate)
• Authentication: JJWT (io.jsonwebtoken), Spring OAuth2 Client (Google & GitHub)
• Database: MySQL
• Utilities: Lombok, ModelMapper, Maven
• Frontend Companion: React (Vite), Axios Interceptors, React Router (auth-app-frontend)

API Endpoints


Authentication (/api/v1/auth)


Method	Endpoint	Access	Description
POST
	/api/v1/auth/register	Public	Register a new LOCAL user with default ROLE_USER
POST
	/api/v1/auth/login	Public	Authenticate credentials, return accessToken & set HttpOnly refresh cookie
POST
	/api/v1/auth/refresh	Cookie	Validate & rotate jti refresh token, return new accessToken
POST
	/api/v1/auth/logout	Cookie	Revoke active jti in database & clear HttpOnly cookie
GET
	/oauth2/authorization/google	Public	Initiate Google OAuth2 login flow
GET
	/oauth2/authorization/github	Public	Initiate GitHub OAuth2 login flow


Users & Admin (/api/v1/users)


Method	Endpoint	Access	Description
GET
	/api/v1/users/me	Authenticated	Fetch currently authenticated user profile & roles
GET
	/api/v1/users	ROLE_ADMIN	List all registered users
GET
	/api/v1/users/id/{id}	Authenticated	Fetch user details by UUID
DELETE
	/api/v1/users/id/{id}	ROLE_ADMIN	Delete user and cascade-remove associated refresh tokens


Local Setup & Environment Variables


1. Prerequisites

• JDK 17+ and Maven
• MySQL running locally (database auth_app)
• Google Cloud & GitHub OAuth2 Client credentials

2. Required Environment Variables

Configure the following environment variables in your IDE or shell before starting the application:
bash
DB_PASSWORD=your_mysql_password
JWT_SECRET=your_base64_encoded_256bit_secret_key

GOOGLE_CLIENT_ID=your_google_client_id
GOOGLE_CLIENT_SECRET=your_google_client_secret

GITHUB_CLIENT_ID=your_github_client_id
GITHUB_CLIENT_SECRET=your_github_client_secret

ADMIN_EMAIL=admin@authapp.com
ADMIN_PASSWORD=your_strong_admin_password


3. Run the Application

bash
./mvnw spring-boot:run

The API starts on http://localhost:8083 and accepts credentialed CORS requests from http://localhost:5173.


#screenshots:
<img width="864" height="1066" alt="image" src="https://github.com/user-attachments/assets/2c6a8f1a-b050-4f8f-b0de-4b938905b6d4" />
<img width="820" height="926" alt="image" src="https://github.com/user-attachments/assets/5ba1ed69-2e7f-465f-8b37-36bf8ed730af" />

