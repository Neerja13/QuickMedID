# Secure Login and Registration System

A secure authentication system built with Java Spring Boot, featuring user registration, login, and password encryption using BCrypt.

## Features

- ✅ **Secure User Registration** - Register new users with name, email, and password
- ✅ **Secure User Login** - Authenticate users with email and password
- ✅ **Password Encryption** - BCrypt password hashing for security
- ✅ **MySQL Database** - Persistent data storage
- ✅ **REST API** - Clean REST endpoints for authentication
- ✅ **Modern UI** - Beautiful, responsive frontend with HTML/CSS/JavaScript
- ✅ **Form Validation** - Client-side and server-side validation
- ✅ **CORS Support** - Cross-origin resource sharing enabled
- ✅ **Error Handling** - Comprehensive error handling and user feedback

## Technology Stack

### Backend
- **Java 17**
- **Spring Boot 3.2.0**
- **Spring Security** - Authentication and authorization
- **Spring Data JPA** - Database operations
- **MySQL** - Database
- **BCrypt** - Password hashing
- **Maven** - Dependency management

### Frontend
- **HTML5** - Structure
- **CSS3** - Modern styling with gradients and animations
- **JavaScript (ES6+)** - Client-side logic and API calls
- **Fetch API** - HTTP requests

## Prerequisites

Before running this application, make sure you have the following installed:

1. **Java 17** or higher
2. **Maven 3.6** or higher
3. **MySQL 8.0** or higher
4. **Git** (for cloning the repository)

## Setup Instructions

### 1. Clone the Repository
```bash
git clone <repository-url>
cd auth-system
```

### 2. Database Setup

1. **Start MySQL Server**
   ```bash
   # On Windows
   net start mysql
   
   # On macOS/Linux
   sudo systemctl start mysql
   ```

2. **Create Database** (Optional - the application will create it automatically)
   ```sql
   CREATE DATABASE auth_system;
   ```

3. **Update Database Configuration**
   
   Edit `src/main/resources/application.properties` and update the database credentials:
   ```properties
   spring.datasource.username=your_mysql_username
   spring.datasource.password=your_mysql_password
   ```

### 3. Build and Run the Application

1. **Build the Project**
   ```bash
   mvn clean install
   ```

2. **Run the Application**
   ```bash
   mvn spring-boot:run
   ```

   Or run the JAR file:
   ```bash
   java -jar target/auth-system-1.0.0.jar
   ```

3. **Access the Application**
   - Frontend: http://localhost:8080
   - Health Check: http://localhost:8080/api/auth/health

## API Endpoints

### Authentication Endpoints

| Method | Endpoint | Description | Request Body |
|--------|----------|-------------|--------------|
| POST | `/api/auth/register` | Register a new user | `{"name": "string", "email": "string", "password": "string"}` |
| POST | `/api/auth/login` | Login user | `{"email": "string", "password": "string"}` |
| GET | `/api/auth/health` | Health check | None |

### Request/Response Examples

#### Register User
```bash
POST /api/auth/register
Content-Type: application/json

{
    "name": "John Doe",
    "email": "john@example.com",
    "password": "password123"
}
```

**Success Response:**
```json
{
    "success": true,
    "message": "User registered successfully",
    "user": {
        "id": 1,
        "name": "John Doe",
        "email": "john@example.com",
        "createdAt": "2024-01-15T10:30:00"
    },
    "timestamp": "2024-01-15T10:30:00"
}
```

#### Login User
```bash
POST /api/auth/login
Content-Type: application/json

{
    "email": "john@example.com",
    "password": "password123"
}
```

**Success Response:**
```json
{
    "success": true,
    "message": "Login successful",
    "user": {
        "id": 1,
        "name": "John Doe",
        "email": "john@example.com",
        "createdAt": "2024-01-15T10:30:00"
    },
    "timestamp": "2024-01-15T10:30:00"
}
```

## Project Structure

```
auth-system/
├── src/
│   ├── main/
│   │   ├── java/com/health/
│   │   │   ├── AuthSystemApplication.java
│   │   │   ├── config/
│   │   │   │   └── SecurityConfig.java
│   │   │   ├── controller/
│   │   │   │   └── AuthController.java
│   │   │   ├── dto/
│   │   │   │   ├── AuthResponse.java
│   │   │   │   ├── LoginRequest.java
│   │   │   │   └── RegisterRequest.java
│   │   │   ├── entity/
│   │   │   │   └── User.java
│   │   │   ├── repository/
│   │   │   │   └── UserRepository.java
│   │   │   └── service/
│   │   │       └── UserService.java
│   │   └── resources/
│   │       ├── static/
│   │       │   ├── css/
│   │       │   │   └── style.css
│   │       │   ├── js/
│   │       │   │   └── auth.js
│   │       │   └── index.html
│   │       └── application.properties
│   └── test/
├── pom.xml
└── README.md
```

## Security Features

1. **Password Hashing**: All passwords are hashed using BCrypt with salt
2. **Input Validation**: Server-side validation for all inputs
3. **SQL Injection Prevention**: Using JPA/Hibernate with parameterized queries
4. **CORS Configuration**: Properly configured for cross-origin requests
5. **Error Handling**: Secure error messages that don't expose sensitive information

## Frontend Features

1. **Responsive Design**: Works on desktop, tablet, and mobile devices
2. **Modern UI**: Beautiful gradient design with smooth animations
3. **Form Validation**: Real-time client-side validation
4. **Loading States**: Visual feedback during API calls
5. **Error Handling**: User-friendly error messages
6. **Auto-redirect**: Automatic redirect to login after successful registration

## Testing the Application

1. **Start the application** using the instructions above
2. **Open your browser** and navigate to http://localhost:8080
3. **Register a new user** using the registration form
4. **Login with the registered credentials** using the login form
5. **Test the API endpoints** using tools like Postman or curl

## Troubleshooting

### Common Issues

1. **Database Connection Error**
   - Ensure MySQL is running
   - Check database credentials in `application.properties`
   - Verify database exists

2. **Port Already in Use**
   - Change the port in `application.properties`: `server.port=8081`

3. **Java Version Issues**
   - Ensure Java 17+ is installed: `java -version`
   - Set JAVA_HOME environment variable

4. **Maven Build Issues**
   - Clean and rebuild: `mvn clean install`
   - Check Maven version: `mvn -version`

### Logs

Check the application logs for detailed error information:
```bash
# View logs in real-time
tail -f logs/application.log
```

## Contributing

1. Fork the repository
2. Create a feature branch
3. Make your changes
4. Add tests if applicable
5. Submit a pull request

## License

This project is licensed under the MIT License.

## Support

For support and questions, please open an issue in the repository. 