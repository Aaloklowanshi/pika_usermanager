# JWT Authentication Refactor

## Changes Made

This refactoring completely overhauls the JWT authentication system to make it production-ready and fully functional. Here's what was changed:

### 1. **Dependencies (pom.xml)**
- Added `spring-boot-starter-security` for proper Spring Security integration

### 2. **JWT Utility (JwtUtil.java)**
- Added `@Value` annotations to make JWT secret and expiration time configurable
- Improved error handling with try-catch blocks
- Made `extractUsername()` return null on error instead of throwing exception
- Better exception handling with specific `JwtException` catching

### 3. **Security Filter (JwtFilter.java)**
- Removed the @Bean for ModelMapper (should be in config)
- Added try-catch block for better error handling
- Added logging for debugging authentication failures

### 4. **Security Configuration (SecurityConfig.java)**
- Added `SessionCreationPolicy.STATELESS` for stateless session management (required for JWT)
- Fixed endpoint paths (`/user/signup` instead of `/signup`)
- Added `ModelMapper` bean (moved from JwtFilter)
- Added exception handling entry point for authentication failures
- Imported `UsernamePasswordAuthenticationFilter` directly

### 5. **User Repository (UserRepository.java)**
- Fixed generic type from `Long` to `String` (since username is the primary key)

### 6. **User Service (UserService.java)**
- Changed `createUser()` to return the created User entity
- Changed `authenticateUser()` to return `User` object instead of boolean
- Added `userExists()` method to check for duplicate users

### 7. **User Controller (UserController.java)**
- Added validation using `@Valid` annotation
- Proper error handling and response messages
- Added duplicate user check before signup
- Removed unnecessary imports
- Added proper endpoint mapping with `/user` base path
- Created `LoginResponse` class to return both token and user data
- Proper HTTP status codes for all scenarios
- Null password in response for security

### 8. **Application Properties (application.properties)**
- Added configurable JWT secret: `jwt.secret`
- Added configurable JWT expiration: `jwt.expiration` (in milliseconds)

### 9. **Global Exception Handler (GlobalExceptionHandler.java)** [NEW]
- Centralized exception handling
- Validation error responses with field-level details
- Generic exception handler for unexpected errors

## Testing the API

### 1. **Signup Endpoint**
```bash
POST http://localhost:8001/user/signup
Content-Type: application/json

{
  "username": "testuser123",
  "firstName": "John",
  "lastName": "Doe",
  "email": "john@example.com",
  "password": "Password123!",
  "company": "ACME Corp"
}
```

**Expected Response (201 Created):**
```json
{
  "message": "User created successfully",
  "data": {
    "username": "testuser123",
    "firstName": "John",
    "lastName": "Doe",
    "email": "john@example.com",
    ...
  },
  "status": "CREATED"
}
```

### 2. **Login Endpoint**
```bash
POST http://localhost:8001/user/login
Content-Type: application/json

{
  "username": "testuser123",
  "password": "Password123!"
}
```

**Expected Response (200 OK):**
```json
{
  "message": "Login successful",
  "data": {
    "token": "eyJhbGciOiJIUzI1NiJ9.eyJzdWIiOiJ0ZXN0dXNlcjEyMyIsImlhdCI6MTY4NzYwODAwMCwiZXhwIjoxNjg3NjExNjAwfQ.xxx",
    "user": {
      "username": "testuser123",
      "firstName": "John",
      "lastName": "Doe",
      "email": "john@example.com",
      "password": null,
      ...
    }
  },
  "status": "OK"
}
```

### 3. **Using the JWT Token**
Once you have the token from login, include it in subsequent requests:

```bash
GET http://localhost:8001/user/protected-endpoint
Authorization: Bearer eyJhbGciOiJIUzI1NiJ9.eyJzdWIiOiJ0ZXN0dXNlcjEyMyIsImlhdCI6MTY4NzYwODAwMCwiZXhwIjoxNjg3NjExNjAwfQ.xxx
```

## Error Scenarios

### Duplicate User
```json
{
  "message": "User already exists",
  "data": null,
  "status": "CONFLICT"
}
```

### Invalid Credentials During Login
```json
{
  "message": "Invalid username or password",
  "data": null,
  "status": "UNAUTHORIZED"
}
```

### Validation Errors During Signup
```json
{
  "message": "Validation failed: Invalid username, Invalid email",
  "data": null,
  "status": "BAD_REQUEST"
}
```

### Missing Token or Invalid Token
```
401 Unauthorized
Unauthorized
```

## Configuration

You can override JWT settings in `application.properties`:

```properties
# JWT Configuration
jwt.secret=your_super_secret_key_which_is_long_enough_and_secure_123456789!@#$%^&*()
jwt.expiration=3600000  # 1 hour in milliseconds
```

## Key Features

✅ **Stateless Authentication**: Uses JWT tokens instead of sessions  
✅ **Password Encryption**: Using BCrypt for password hashing  
✅ **Input Validation**: Regex patterns for username, email, password  
✅ **Error Handling**: Centralized exception handling with proper HTTP status codes  
✅ **Configurable**: JWT secret and expiration time can be configured  
✅ **Security**: CSRF disabled, proper session management, authentication entry point  
✅ **User Validation**: Duplicate user detection during signup  

## Build and Run

```bash
# Clean and build
./mvnw clean package

# Run the application
./mvnw spring-boot:run

# Or run the JAR directly
java -jar target/pika_user_manager-0.0.1-SNAPSHOT.jar
```

The application will start on port 8001 as configured in `application.properties`.

## Notes

- The JWT token expires after 1 hour (3600000 ms) by default
- Passwords are hashed using BCrypt with 10 rounds (default strength)
- All endpoints except `/user/signup` and `/user/login` require a valid JWT token in the Authorization header
- The filter automatically validates and sets the authentication context for valid JWT tokens

