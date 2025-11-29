# Spring Boot Security with JWT and Refresh Token

This is a demo project showcasing user authentication and authorization using Spring Boot, Spring Security, JWT (JSON Web Tokens), and a refresh token mechanism.

## Technologies Used

- **Spring Boot 3.2.5:** Framework for creating stand-alone, production-grade Spring-based Applications.
- **Spring Security:** A powerful and highly customizable authentication and access-control framework.
- **JSON Web Token (JWT):** Used for creating access tokens that assert some number of claims.
- **Thymeleaf:** A modern server-side Java template engine for both web and standalone environments.
- **PostgreSQL:** As the primary database.
- **Lombok:** Java library that automatically plugs into your editor and build tools to spur up your java.
- **Maven:** Dependency management.

## Authentication Flow

The authentication process is stateless, meaning the server does not store any session information. Instead, it relies on JWTs sent by the client in each request.

```mermaid
sequenceDiagram
    participant Client
    participant Server

    Client->>Server: POST /login (username, password)
    Server->>Server: Validate credentials
    alt Credentials are valid
        Server->>Server: Generate Access Token (JWT)
        Server->>Server: Generate Refresh Token (JWT)
        Server-->>Client: Return Access & Refresh Tokens in HTTPOnly Cookies
    else Credentials are invalid
        Server-->>Client: Return Unauthorized (401)
    end

    Client->>Server: GET /home (with Access Token Cookie)
    Server->>Server: Validate Access Token
    alt Token is valid
        Server-->>Client: Return protected resource
    else Token is invalid/expired
        Server-->>Client: Return Unauthorized (401)
    end

    Client->>Server: POST /token/refresh (with Refresh Token Cookie)
    Server->>Server: Validate Refresh Token
    alt Token is valid
        Server->>Server: Generate new Access Token
        Server-->>Client: Return new Access Token in HTTPOnly Cookie
    else Token is invalid/expired
        Server-->>Client: Return Unauthorized (401)
    end
```

## Refresh Token Mechanism

The refresh token is a special token used to obtain a new access token. This is important because access tokens are short-lived, which enhances security by minimizing the time an attacker has to use a stolen token.

### Why is the Refresh Token feature important?

1.  **Improved Security:** Short-lived access tokens reduce the risk of session hijacking. If an access token is compromised, it quickly becomes useless.
2.  **Better User Experience:** The refresh token allows the user to stay logged in for a longer period without having to re-enter their credentials. When the access token expires, the application can silently request a new one using the refresh token.
3.  **Reduced Server Load:** The server only needs to perform a full authentication (validating username and password) once. Subsequent token refreshes are less resource-intensive.

## Application Screenshots

### Register Page

![Register Page](register.PNG)

### Login Page

![Login Page](login.PNG)

### Home Page

![Home Page](home.PNG)
