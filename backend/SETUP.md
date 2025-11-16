# Quick Setup Guide

## Prerequisites
1. Install Java 17 or higher
2. Install Maven 3.6+
3. Install and start MongoDB

## Steps to Run

1. **Start MongoDB**
   ```bash
   # Windows: Start MongoDB service
   # Linux/Mac: sudo systemctl start mongod
   ```

2. **Build the project**
   ```bash
   cd backend
   mvn clean install
   ```

3. **Run the application**
   ```bash
   mvn spring-boot:run
   ```

4. **Access the API**
   - Base URL: http://localhost:8080
   - API Documentation: http://localhost:8080/api

## Default Users

After first run, these users are automatically created:

- **Admin**: username=`admin`, password=`admin123`
- **Student**: username=`STU001`, password=`student123`

## Testing the API

### Login (Student)
```bash
curl -X POST http://localhost:8080/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{"userType":"student","username":"STU001","password":"student123"}'
```

### Login (Admin)
```bash
curl -X POST http://localhost:8080/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{"userType":"admin","username":"admin","password":"admin123"}'
```

## Frontend Integration

Update `js/api.js` in the frontend:
```javascript
const API_BASE_URL = 'http://localhost:8080/api';
```

## Troubleshooting

- **MongoDB Connection Error**: Ensure MongoDB is running on port 27017
- **Port 8080 in use**: Change `server.port` in `application.properties`
- **Build errors**: Ensure Java 17+ and Maven are properly installed

