# Spring Security & JWT Authentication Implementation

## Overview
This document describes the Spring Security and JWT authentication implementation for the AI Pricing Platform Phase 1 API.

## Architecture

### Components

1. **User Entity** (`com.pricing.auth.entity.User`)
   - JPA entity implementing Spring Security's `UserDetails` interface
   - Stores user credentials, roles, and metadata
   - Supports ANALYST and ADMIN roles

2. **JwtTokenProvider** (`com.pricing.auth.provider.JwtTokenProvider`)
   - Generates and validates JWT tokens
   - Manages access tokens (1 hour expiration) and refresh tokens (24 hours expiration)
   - Extracts claims from tokens (username, userId, role)

3. **JwtAuthenticationFilter** (`com.pricing.auth.filter.JwtAuthenticationFilter`)
   - Intercepts HTTP requests to extract JWT tokens
   - Validates tokens and sets Spring Security context
   - Runs once per request before authentication

4. **SecurityConfig** (`com.pricing.ingestion.config.SecurityConfig`)
   - Configures Spring Security filter chain
   - Sets up CORS, CSRF, and session policies
   - Defines endpoint authorization rules
   - Configures password encoder (BCrypt)

5. **AuthController** (`com.pricing.ingestion.controller.AuthController`)
   - POST `/api/v1/auth/login` - Authenticate and receive JWT tokens
   - POST `/api/v1/auth/refresh` - Refresh access token using refresh token

6. **CustomUserDetailsService** (`com.pricing.ingestion.service.CustomUserDetailsService`)
   - Loads user details from database for Spring Security
   - Implements `UserDetailsService` interface

7. **TestDataInitializer** (`com.pricing.ingestion.config.TestDataInitializer`)
   - Auto-creates test users on application startup
   - Test credentials: analyst/analyst123 (ANALYST role), admin/admin123 (ADMIN role)

## Endpoint Security

### Protected Endpoints

| Method | Endpoint | Role Required | Description |
|--------|----------|---------------|-------------|
| POST | `/api/v1/files/upload` | ANALYST | Upload pricing CSV file |
| POST | `/api/v1/scenarios/compare` | ANALYST | Compare pricing scenarios |
| DELETE | `/api/v1/files/{id}` | ADMIN | Delete pricing file |

### Public Endpoints

| Method | Endpoint | Description |
|--------|----------|-------------|
| POST | `/api/v1/auth/login` | Login and get JWT tokens |
| POST | `/api/v1/auth/refresh` | Refresh access token |
| GET | `/swagger-ui/**` | Swagger UI documentation |
| GET | `/v3/api-docs/**` | OpenAPI specification |

## Authentication Flow

### Login Flow
```
1. Client sends POST /api/v1/auth/login with username and password
2. AuthController validates credentials using AuthenticationManager
3. JwtTokenProvider generates access token (1 hour) and refresh token (24 hours)
4. Client receives AuthResponse with both tokens
5. Client includes access token in Authorization header: "Bearer <token>"
```

### Token Validation Flow
```
1. Client sends request with "Authorization: Bearer <token>" header
2. JwtAuthenticationFilter intercepts request
3. Token is extracted and validated using JwtTokenProvider
4. User claims (username, role) are extracted from token
5. Spring Security context is populated with user and authorities
6. Request proceeds to protected resource
```

### Token Refresh Flow
```
1. When access token expires, client calls POST /api/v1/auth/refresh
2. AuthController validates refresh token
3. New access token and refresh token are generated
4. Client updates stored tokens
```

## Configuration

### JWT Settings (application.yml)
```yaml
app:
  jwt:
    secret: "your-secret-key-change-this-in-production-must-be-at-least-32-characters-long!"
    expiration: 3600000  # 1 hour in milliseconds
    refresh-expiration: 86400000  # 24 hours in milliseconds
```

**⚠️ IMPORTANT**: Change the `jwt.secret` in production to a strong, randomly generated key of at least 32 characters.

### CORS Configuration
Allowed origins (modify in SecurityConfig for production):
- http://localhost:3000 (React frontend)
- http://localhost:4200 (Angular frontend)

Allowed methods: GET, POST, PUT, DELETE, OPTIONS
Allowed headers: Authorization, Content-Type

## User Roles

### ANALYST Role
- Can upload pricing files
- Can compare pricing scenarios
- Cannot delete files

### ADMIN Role
- Can delete pricing files
- Cannot upload files or compare scenarios (intentional separation of duties)

## Dependencies

### Added Maven Dependencies

**common/pom.xml:**
- `spring-boot-starter-security` - Spring Security framework
- `jjwt-api:0.12.3` - JWT API for token handling
- `jjwt-impl:0.12.3` - JWT implementation
- `jjwt-jackson:0.12.3` - Jackson integration for JWT

**pricing-ingestion-service/pom.xml:**
- `spring-boot-starter-security` - Security starter
- `spring-security-test` - Security testing utilities

## Testing

### Unit Tests
- **JwtTokenProviderTest**: Tests token generation, validation, and claim extraction
  - Token generation and validation
  - Claim extraction (username, userId, role)
  - Token expiration detection
  - Parameterized tests for different roles

### Integration Tests
- **AuthControllerIntegrationTest**: Tests authentication endpoints
  - Login with valid/invalid credentials
  - Token refresh functionality
  - Token claim consistency

- **FileUploadControllerSecurityTest**: Tests endpoint authorization
  - ANALYST can upload files
  - ADMIN cannot upload files
  - ADMIN can delete files
  - ANALYST cannot delete files
  - Unauthenticated access denied
  - Invalid token format rejected

## Test Users

Default test users created on application startup (in development):

| Username | Password | Role | Email |
|----------|----------|------|-------|
| analyst | analyst123 | ANALYST | analyst@pricing.com |
| admin | admin123 | ADMIN | admin@pricing.com |

## Example API Usage

### Login
```bash
curl -X POST http://localhost:8080/api/v1/auth/login \
  -H "Content-Type: application/json" \
  -d '{
    "username": "analyst",
    "password": "analyst123"
  }'
```

Response:
```json
{
  "accessToken": "eyJhbGciOiJIUzI1NiJ9...",
  "refreshToken": "eyJhbGciOiJIUzI1NiJ9...",
  "tokenType": "Bearer",
  "expiresIn": 3600000
}
```

### Upload File (Authenticated as ANALYST)
```bash
curl -X POST http://localhost:8080/api/v1/files/upload \
  -H "Authorization: Bearer <access_token>" \
  -F "file=@pricing_202406.csv" \
  -F "fileType=TRIAD"
```

### Refresh Token
```bash
curl -X POST http://localhost:8080/api/v1/auth/refresh \
  -H "Content-Type: application/json" \
  -d '{
    "refreshToken": "<refresh_token>"
  }'
```

## Security Considerations

### Production Checklist
- [ ] Change JWT secret to a strong, random value (minimum 32 characters)
- [ ] Update CORS allowed origins to match your frontend domain(s)
- [ ] Enable HTTPS/TLS for all API endpoints
- [ ] Set secure cookie flags if using cookies (currently using Bearer tokens)
- [ ] Implement rate limiting on /auth/login endpoint
- [ ] Add API key validation for service-to-service communication
- [ ] Monitor and log all authentication failures
- [ ] Implement token rotation policy
- [ ] Add multi-factor authentication (optional but recommended)
- [ ] Audit user access logs regularly

### Token Security
- Access tokens are short-lived (1 hour) to minimize exposure if compromised
- Refresh tokens are longer-lived (24 hours) but used only to get new access tokens
- Tokens are signed with HMAC-SHA256 algorithm
- Tokens expire automatically; client must refresh or re-authenticate

### Password Security
- Passwords are hashed using BCrypt with configurable strength
- No passwords are stored in plain text
- Passwords are never returned in API responses

## Future Enhancements

1. **Token Revocation**: Implement blacklist for revoked tokens
2. **Multi-Factor Authentication**: Add TOTP/SMS-based MFA
3. **OAuth2 Integration**: Support third-party authentication providers
4. **API Keys**: For service-to-service authentication
5. **Audit Logging**: Track all authentication events
6. **User Management**: Add endpoints to create/update users (admin only)
7. **Role-Based Access Control**: More granular permission system
8. **Token Signing**: Use asymmetric keys (RSA) instead of HMAC

## Troubleshooting

### Token Validation Errors
- **Invalid signature**: Check JWT secret configuration
- **Token expired**: Refresh token using refresh endpoint
- **Malformed token**: Ensure "Bearer " prefix in Authorization header

### Authentication Failures
- **User not found**: Verify username exists in database
- **Invalid password**: Check password matches hashed value
- **Account disabled**: Check user.enabled flag in database

### CORS Issues
- **No 'Access-Control-Allow-Origin' header**: Check CORS configuration in SecurityConfig
- **Preflight request fails**: Ensure OPTIONS method is allowed

## References

- [Spring Security Documentation](https://spring.io/projects/spring-security)
- [JJWT Library](https://github.com/jwtk/jjwt)
- [JWT.io - JWT Introduction](https://jwt.io/introduction)
- [Spring Security 6.x Migration Guide](https://spring.io/blog/2022/02/21/spring-security-without-the-websecurityconfigureradapter)
