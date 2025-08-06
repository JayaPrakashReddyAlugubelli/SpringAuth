# React + Spring Boot JWT + OTP Authentication System

A full-stack authentication system with React frontend and Spring Boot backend featuring JWT authentication and OTP verification.

## Features

- **User Registration**: Secure user registration with validation
- **Login with OTP**: Two-factor authentication using email OTP
- **JWT Authentication**: Stateless authentication using JWT tokens
- **OTP Regeneration**: Ability to resend OTP when expired
- **Protected Routes**: Secure endpoints requiring authentication
- **Modern UI**: Beautiful and responsive React interface
- **Email Integration**: Automatic OTP delivery via email

## Tech Stack

### Frontend
- React 18 with TypeScript
- React Router for navigation
- Axios for API calls
- CSS for styling

### Backend
- Spring Boot 3.2.0
- Spring Security with JWT
- Spring Data JPA
- H2 Database (for development)
- JavaMail for email sending
- Maven for dependency management

## Project Structure

```
├── frontend/                 # React frontend
│   ├── src/
│   │   ├── components/      # React components
│   │   ├── context/         # Authentication context
│   │   ├── services/        # API services
│   │   └── ...
│   └── package.json
├── backend/                  # Spring Boot backend
│   ├── src/main/java/
│   │   └── com/auth/system/
│   │       ├── controller/  # REST controllers
│   │       ├── service/     # Business logic
│   │       ├── repository/  # Data access
│   │       ├── model/       # Entity models
│   │       ├── dto/         # Data transfer objects
│   │       ├── security/    # JWT and security
│   │       └── config/      # Configuration
│   └── pom.xml
└── README.md
```

## Setup Instructions

### Prerequisites
- Node.js (v16 or higher)
- Java 17 or higher
- Maven 3.6 or higher

### Backend Setup

1. **Navigate to backend directory:**
   ```bash
   cd backend
   ```

2. **Database Setup:**
   - Ensure MySQL is running on `127.0.0.1:3306`
   - The application will automatically create the `Python_login` database and tables
   - Alternatively, run the `database_init.sql` script manually

3. **Email Configuration:**
   - Gmail SMTP is already configured with your credentials
   - Ensure 2-factor authentication is enabled on your Gmail account
   - If you encounter email issues, generate an App Password and update the configuration

4. **Configure JWT Secret (Optional):**
   Edit `src/main/resources/application.properties`:
   ```properties
   jwt.secret=your-very-long-and-secure-secret-key-here
   ```

4. **Run the Spring Boot application:**
   ```bash
   mvn spring-boot:run
   ```
   
   The backend will start on `http://localhost:8080`

### Frontend Setup

1. **Navigate to frontend directory:**
   ```bash
   cd frontend
   ```

2. **Install dependencies:**
   ```bash
   npm install
   ```

3. **Start the development server:**
   ```bash
   npm start
   ```
   
   The frontend will start on `http://localhost:3000`

## API Endpoints

### Authentication Endpoints
- `POST /api/auth/register` - User registration
- `POST /api/auth/login` - User login (sends OTP)
- `POST /api/auth/verify-otp` - Verify OTP and get JWT
- `POST /api/auth/resend-otp` - Resend OTP

### Protected Endpoints
- `GET /api/home/welcome` - Welcome message
- `GET /api/home/profile` - User profile

## Usage Flow

1. **Registration:**
   - User visits `/register`
   - Fills in username, email, and password
   - System validates and creates account
   - Redirects to login page

2. **Login:**
   - User visits `/login`
   - Enters username and password
   - System validates credentials and sends OTP to email
   - OTP popup appears

3. **OTP Verification:**
   - User enters 6-digit OTP from email
   - System validates OTP
   - If valid: generates JWT token and redirects to `/home`
   - If expired: shows resend option

4. **OTP Resend:**
   - If OTP expires, user can click "Resend OTP"
   - System generates new OTP and sends to email
   - User can enter new OTP

5. **Protected Access:**
   - After successful login, user can access `/home`
   - JWT token is stored in localStorage
   - Token is automatically included in API requests

## Database Schema

### Users Table
```sql
CREATE TABLE users (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    username VARCHAR(255) UNIQUE NOT NULL,
    email VARCHAR(255) UNIQUE NOT NULL,
    password VARCHAR(255) NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);
```

### OTP Codes Table
```sql
CREATE TABLE otp_codes (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    user_id BIGINT NOT NULL,
    otp_code VARCHAR(6) NOT NULL,
    expiry_time TIMESTAMP NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);
```

## Security Features

- **Password Hashing**: BCrypt password encryption
- **JWT Tokens**: Stateless authentication
- **CORS Configuration**: Secure cross-origin requests
- **Input Validation**: Server-side validation
- **OTP Expiry**: 5-minute OTP expiration
- **SQL Injection Protection**: JPA/Hibernate protection

## Development Notes

### Email Configuration
For development, you can use:
- Gmail SMTP (requires App Password)
- Mailtrap for testing
- Local SMTP server

### Database
- MySQL database (Python_login)
- Tables are automatically created by JPA
- Database initialization script provided

### JWT Configuration
- Tokens expire in 24 hours (configurable)
- Secret key should be at least 256 bits for production

## Troubleshooting

### Common Issues

1. **Email not sending:**
   - Check email credentials in `application.properties`
   - Ensure 2FA is enabled for Gmail
   - Use App Password instead of regular password

2. **CORS errors:**
   - Ensure backend is running on port 8080
   - Check CORS configuration in SecurityConfig

3. **JWT token issues:**
   - Verify JWT secret is properly configured
   - Check token expiration settings

4. **Database connection:**
   - MySQL database: `Python_login`
   - Host: `127.0.0.1:3306`
   - Username: `root`, Password: `root`
   - Tables are automatically created by JPA

## Production Deployment

### Backend
- MySQL database is already configured
- Configure proper JWT secret
- Gmail SMTP is already configured
- Enable HTTPS
- Configure proper CORS origins

### Frontend
- Build for production: `npm run build`
- Serve static files from web server
- Configure environment variables for API URLs

## License

This project is for educational purposes. Feel free to use and modify as needed. 