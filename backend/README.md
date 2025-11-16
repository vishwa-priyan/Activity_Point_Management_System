# Activity Point Management System - Backend

Spring Boot backend application with MongoDB for managing student activity points.

## Technology Stack

- **Spring Boot 3.2.0** - Framework
- **MongoDB** - Database
- **Spring Security** - Authentication & Authorization
- **JWT** - Token-based authentication
- **Maven** - Build tool
- **Java 17** - Programming language

## Prerequisites

- Java 17 or higher
- Maven 3.6+
- MongoDB 4.4+ (running on localhost:27017)

## Setup Instructions

### 1. Install MongoDB

Make sure MongoDB is installed and running:

```bash
# Windows
# Download and install from https://www.mongodb.com/try/download/community
# Start MongoDB service

# Linux/Mac
sudo systemctl start mongod
# or
brew services start mongodb-community
```

### 2. Configure Application

Update `src/main/resources/application.properties`:

```properties
# MongoDB URI (default: mongodb://localhost:27017/activity_points_db)
spring.data.mongodb.uri=mongodb://localhost:27017/activity_points_db

# JWT Secret (change in production!)
jwt.secret=your-secret-key-change-this-in-production-use-a-strong-random-key

# File upload directory
file.upload-dir=uploads/certificates
```

### 3. Build and Run

```bash
# Navigate to backend directory
cd backend

# Build the project
mvn clean install

# Run the application
mvn spring-boot:run
```

The application will start on `http://localhost:8080`

### 4. Default Credentials

After first run, the following users are created:

**Admin:**
- Username: `admin`
- Password: `admin123`

**Sample Student:**
- Username: `STU001`
- Registration Number: `STU001`
- Password: `student123`

## API Endpoints

### Authentication
- `POST /api/auth/login` - Login (returns JWT token)

### Student APIs (Requires STUDENT role)
- `GET /api/student/profile` - Get student profile
- `GET /api/student/activities` - Get student's activities
- `POST /api/student/activities` - Create new activity
- `PUT /api/student/activities/{id}` - Update activity
- `DELETE /api/student/activities/{id}` - Delete activity

### Admin APIs (Requires ADMIN role)
- `GET /api/admin/activities` - Get all activities (with filters)
  - Query params: `status`, `studentReg`, `activityType`
- `POST /api/admin/activities/{id}/approve` - Approve activity
- `POST /api/admin/activities/{id}/reject` - Reject activity
- `PUT /api/admin/activities/{id}/credit-points` - Update credit points

### Public APIs (No authentication required)
- `GET /api/public/student/{regNumber}` - Get public student data

## Database Schema

### User Collection
```json
{
  "id": "string",
  "username": "string (unique)",
  "password": "string (encrypted)",
  "role": "STUDENT | ADMIN",
  "email": "string",
  "enabled": "boolean"
}
```

### Student Collection
```json
{
  "id": "string",
  "registrationNumber": "string (unique)",
  "name": "string",
  "email": "string (unique)",
  "userId": "string (reference to User)",
  "totalPoints": "number",
  "activities": ["array of Activity references"]
}
```

### Activity Collection
```json
{
  "id": "string",
  "student": "Student reference",
  "activityType": "string",
  "eventName": "string",
  "organizingBody": "string",
  "eventDate": "date",
  "description": "string",
  "certificateUrl": "string",
  "creditPoints": "number",
  "status": "PENDING | APPROVED | REJECTED",
  "rejectionReason": "string"
}
```

## Default Credit Points

- Technical Talk: 5
- Paper Presenter: 10
- Non-Technical Participant: 2
- Student Volunteer: 3
- Technical Participant: 4
- Student Council Member: 5
- Office Bearer: 8
- Class Representative: 4
- Club Member: 3
- Organizer: 6
- Coordinator: 5
- First Place: 15
- Second Place: 10
- Third Place: 5

## File Upload

Certificates are stored in the `uploads/certificates` directory (relative to project root). The directory is created automatically on first run.

Supported formats: Images (JPG, PNG, etc.) and PDF files.

## Security

- JWT-based authentication
- Password encryption using BCrypt
- Role-based access control (RBAC)
- CORS enabled for frontend integration

## Testing with Postman/cURL

### Login Example:
```bash
curl -X POST http://localhost:8080/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{
    "userType": "student",
    "username": "STU001",
    "password": "student123"
  }'
```

### Create Activity (with token):
```bash
curl -X POST http://localhost:8080/api/student/activities \
  -H "Authorization: Bearer YOUR_JWT_TOKEN" \
  -F "activityType=Technical Talk" \
  -F "eventName=Tech Conference 2024" \
  -F "organizingBody=Computer Science Department" \
  -F "eventDate=2024-01-15" \
  -F "description=Attended technical talk" \
  -F "certificate=@/path/to/certificate.pdf"
```

## Troubleshooting

1. **MongoDB Connection Error**: Ensure MongoDB is running and accessible
2. **Port Already in Use**: Change `server.port` in `application.properties`
3. **File Upload Error**: Check directory permissions for `uploads/certificates`
4. **JWT Token Invalid**: Ensure token is included in `Authorization: Bearer <token>` header

## Production Considerations

1. Change JWT secret to a strong random key
2. Use environment variables for sensitive configuration
3. Enable HTTPS
4. Configure proper CORS origins
5. Set up MongoDB authentication
6. Implement proper logging and monitoring
7. Add rate limiting
8. Set up backup strategy for MongoDB

