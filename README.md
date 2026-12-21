# Auth App — Spring Boot Authentication & Role-Based Authorization Service

A security-focused, full-stack authentication and authorization application built using **Spring Boot, Spring Security, JWT, OAuth2, and MySQL**, with a decoupled React (Vite) frontend.

The application implements a dual-token authentication architecture with short-lived access tokens and database-backed refresh token rotation. It supports local authentication, Google and GitHub OAuth2 login, role-based access control, and secure session management.

## Key Features

### 1. Dual-Token Authentication Architecture

- **Access Token (JWT):**
  - Short-lived JWT used to authenticate API requests.
  - Sent through the `Authorization: Bearer` header.
  - Stored in frontend memory rather than localStorage or sessionStorage.
- **Refresh Token:**
  - JWT stored in an HttpOnly, SameSite cookie.
  - Persisted in MySQL using a unique JWT ID (`jti`).
  - Used to obtain new access tokens without requiring the user to log in again.

### 2. Refresh Token Rotation & Replay Detection

- Every `/api/v1/auth/refresh` request validates the refresh token and its associated database record.
- The existing refresh token is revoked when rotation succeeds.
- A new access token and refresh token pair is issued.
- Reuse of a revoked refresh token is rejected through database-backed `jti` validation.

### 3. OAuth2 Authentication (Google & GitHub)

- Integrated Google and GitHub OAuth2 authentication using Spring Security OAuth2 Client.
- Custom OAuth2 authentication success handler.
- Supports LOCAL, GOOGLE and GITHUB authentication providers.
- Links or provisions user accounts following successful OAuth2 authentication.
- Issues a database-backed refresh token cookie after successful OAuth2 authentication.
- Redirects authenticated users to the frontend OAuth success route.

### 4. Role-Based Access Control (RBAC)

- Implements `ROLE_USER` and `ROLE_ADMIN`.
- Uses Spring Security method-level authorization with `@PreAuthorize`.
- Restricts administrative operations to users with the appropriate role.
- Uses an environment-configured admin bootstrapper (`CommandLineRunner`) for initial administrator provisioning.

### 5. Security & Exception Handling

- BCrypt password hashing using Spring Security's `PasswordEncoder`.
- Custom `AuthenticationEntryPoint` for standardized HTTP 401 JSON responses.
- Global exception handling using `@RestControllerAdvice`.
- HttpOnly cookie-based refresh-token storage.
- Externalized sensitive configuration through environment variables.
- Credentialed CORS configuration for the separate frontend.

## Authentication Architecture

The application uses a short-lived access token and a longer-lived refresh token.

**Login flow:**

1. User authenticates using local credentials or OAuth2.
2. Backend validates the authentication request.
3. Backend generates an access token and refresh token.
4. Access token is returned to the frontend.
5. Refresh token is stored in an HttpOnly cookie and its `jti` is persisted in MySQL.

**Token refresh flow:**

1. Frontend calls the refresh endpoint when a new access token is required.
2. Backend validates the refresh token and its database record.
3. The previous refresh token is revoked.
4. A new access token and refresh token are generated.
5. The new refresh token is stored in the database and returned through the cookie.

**Logout flow:**

1. Backend identifies the active refresh token.
2. Its database record is revoked.
3. The refresh cookie is cleared.

## Tech Stack

| Category         | Technologies                          |
| ---------------- | ------------------------------------- |
| Backend          | Java, Spring Boot                     |
| Security         | Spring Security, JWT                  |
| OAuth2           | Google OAuth2, GitHub OAuth2          |
| Token Management | JJWT, Access & Refresh Token Rotation |
| Database         | MySQL                                 |
| Persistence      | Spring Data JPA, Hibernate            |
| Frontend         | React, Vite                           |
| HTTP Client      | Axios, Axios Interceptors             |
| Routing          | React Router                          |
| Utilities        | Lombok, ModelMapper                   |
| Build Tool       | Maven                                 |

**Frontend companion:** React application — `auth-app-frontend`

## API Documentation

### Authentication APIs — `/api/v1/auth`

| Method | Endpoint                | Access         | Description                                                          |
| ------ | ----------------------- | -------------- | -------------------------------------------------------------------- |
| POST   | `/api/v1/auth/register` | Public         | Register a new local user with default `ROLE_USER`                   |
| POST   | `/api/v1/auth/login`    | Public         | Authenticate credentials, return access token and set refresh cookie |
| POST   | `/api/v1/auth/refresh`  | Refresh Cookie | Validate and rotate refresh token                                    |
| POST   | `/api/v1/auth/logout`   | Refresh Cookie | Revoke active refresh token and clear cookie                         |

### OAuth2 APIs

| Method | Endpoint                       | Access | Description                  |
| ------ | ------------------------------ | ------ | ---------------------------- |
| GET    | `/oauth2/authorization/google` | Public | Initiate Google OAuth2 login |
| GET    | `/oauth2/authorization/github` | Public | Initiate GitHub OAuth2 login |

### User & Admin APIs — `/api/v1/users`

| Method | Endpoint                | Access        | Description                               |
| ------ | ----------------------- | ------------- | ----------------------------------------- |
| GET    | `/api/v1/users/me`      | Authenticated | Fetch current user's profile and roles    |
| GET    | `/api/v1/users`         | `ROLE_ADMIN`  | List all registered users                 |
| GET    | `/api/v1/users/id/{id}` | Authenticated | Fetch user details by UUID                |
| DELETE | `/api/v1/users/id/{id}` | `ROLE_ADMIN`  | Delete user and associated refresh tokens |

## Local Setup

### Prerequisites

- JDK 17 or later
- Maven
- MySQL
- Google Cloud OAuth2 credentials
- GitHub OAuth App credentials
- Node.js and npm for the React frontend

### 1. Clone the repository

```bash
git clone <YOUR_BACKEND_REPOSITORY_URL>
cd <YOUR_PROJECT_DIRECTORY>
```

### 2. Configure MySQL

Create a MySQL database:

```sql
CREATE DATABASE auth_app;
```

Configure the database connection using your application's environment variables.

### 3. Configure Environment Variables

Set the following environment variables in your IDE or shell before starting the backend:

```bash
DB_PASSWORD=your_mysql_password

JWT_SECRET=your_base64_encoded_256bit_secret_key

GOOGLE_CLIENT_ID=your_google_client_id
GOOGLE_CLIENT_SECRET=your_google_client_secret

GITHUB_CLIENT_ID=your_github_client_id
GITHUB_CLIENT_SECRET=your_github_client_secret

ADMIN_EMAIL=admin_email
ADMIN_PASSWORD=your_strong_admin_password
```

**Security note:** Never commit real credentials, OAuth client secrets, JWT signing keys, or passwords to GitHub.

### 4. Run the Backend

Using Maven Wrapper:

```bash
./mvnw spring-boot:run
```

The backend starts at:

```text
http://localhost:8083
```

### 5. Frontend Configuration

The React frontend runs separately using Vite.

Expected frontend URL:

```text
http://localhost:5173
```

The backend is configured to accept credentialed CORS requests from the frontend origin.

Refer to the frontend repository for its installation and startup instructions.

## Application Screenshots

### 1. Authentication Portal

Login and registration entry point for local and social authentication.

\<img width="864" alt="Login and signup portal" src="[https://github.com/user-attachments/assets/2c6a8f1a-b050-4f8f-b0de-4b938905b6d4](https://github.com/user-attachments/assets/2c6a8f1a-b050-4f8f-b0de-4b938905b6d4)" />

### 2. User Registration

User registration interface.

\<img width="830" alt="User registration" src="[https://github.com/user-attachments/assets/e5c4309d-6073-4272-8c9e-ead819535889](https://github.com/user-attachments/assets/e5c4309d-6073-4272-8c9e-ead819535889)" />

### 3. User Dashboard

Authenticated user dashboard.

\<img width="1610" alt="User dashboard" src="[https://github.com/user-attachments/assets/33f64f43-eaa8-4fc2-a30b-24d28be15796](https://github.com/user-attachments/assets/33f64f43-eaa8-4fc2-a30b-24d28be15796)" />

### 4. Google OAuth2 Authentication

Google authentication flow.

\<img width="2160" alt="Google OAuth2 authentication" src="[https://github.com/user-attachments/assets/3c417c0a-b3ec-4743-83b6-3d2877a49dbc](https://github.com/user-attachments/assets/3c417c0a-b3ec-4743-83b6-3d2877a49dbc)" />

### 5. GitHub OAuth2 Authentication

GitHub authentication flow.

\<img width="1068" alt="GitHub OAuth2 authentication" src="[https://github.com/user-attachments/assets/b4bc1c71-d06f-42a3-b96a-adfe493b2ab1](https://github.com/user-attachments/assets/b4bc1c71-d06f-42a3-b96a-adfe493b2ab1)" />

### 6. Admin Dashboard

Administrative dashboard displaying registered users, authentication providers, roles, account status, and administrative actions.

\<img width="1572" alt="Admin dashboard" src="[https://github.com/user-attachments/assets/4bea1266-6e9d-43f1-9fc9-1f3144744836](https://github.com/user-attachments/assets/4bea1266-6e9d-43f1-9fc9-1f3144744836)" />

## Project Highlights

- Implemented local authentication and social OAuth2 login.
- Designed a dual-token authentication mechanism.
- Implemented refresh-token rotation with database-backed revocation and reuse detection.
- Integrated role-based authorization for administrative and regular users.
- Built an admin dashboard for registered-user management.
- Separated frontend and backend responsibilities using REST APIs.

## Future Enhancements

- Automated integration and security testing.
- Improved concurrent refresh-token rotation handling.
- Deployment with production-grade configuration and monitoring.
- E-commerce functionality with product, cart, order and payment management.

---

**Author:** Sourabh Pandey

**Project:** Auth App — Spring Boot Authentication & RBAC Service
