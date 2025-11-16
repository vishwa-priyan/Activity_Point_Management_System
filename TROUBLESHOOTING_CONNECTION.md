# Troubleshooting Connection Errors

## Error: `ERR_CONNECTION_RESET` or `Failed to fetch`

This error typically means the backend server is crashing or not responding properly. Here's how to fix it:

### Step 1: Check if Backend is Running

1. Open a terminal/command prompt
2. Navigate to the backend folder:
   ```bash
   cd backend
   ```
3. Check if the server is running:
   ```bash
   # Windows PowerShell
   Test-NetConnection -ComputerName localhost -Port 8080
   
   # Or check in browser
   # Open: http://localhost:8080/api/public/student/STU001
   ```

### Step 2: Check MongoDB Connection

The backend needs MongoDB to be running. Check if MongoDB is running:

```bash
# Windows PowerShell (as Administrator)
Get-Service MongoDB

# If not running, start it:
net start MongoDB
```

If MongoDB is not installed, see `backend/MONGODB_SETUP.md` for installation instructions.

### Step 3: Check Backend Logs

1. Look at the console where you ran `mvn spring-boot:run`
2. Check for any error messages, especially:
   - MongoDB connection errors
   - Port already in use errors
   - Null pointer exceptions

### Step 4: Verify Authentication

1. Make sure you're logged in as admin
2. Check browser console (F12) → Application → Local Storage
3. Verify you have:
   - `token` - should be a JWT token string
   - `userType` - should be "admin"
   - `userData` - should contain user information

### Step 5: Test the API Directly

Open a new browser tab and test:
```
http://localhost:8080/api/auth/login
```

Or use curl/Postman:
```bash
curl -X POST http://localhost:8080/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{"userType":"admin","username":"admin","password":"admin123"}'
```

### Step 6: Common Issues and Solutions

#### Issue: Backend crashes on startup
**Solution**: 
- Check MongoDB is running
- Check port 8080 is not in use
- Look at backend logs for specific error

#### Issue: "Cannot connect to MongoDB"
**Solution**:
- Start MongoDB service: `net start MongoDB` (as Administrator)
- Or use MongoDB Atlas (cloud) - see `backend/MONGODB_SETUP.md`

#### Issue: "401 Unauthorized" or "403 Forbidden"
**Solution**:
- Your session expired - login again
- Check if token is valid in browser Local Storage
- Make sure you logged in as "admin" not "student"

#### Issue: CORS errors
**Solution**:
- The backend CORS is configured for:
  - `http://localhost:8000`
  - `http://localhost:3000`
  - `http://127.0.0.1:5500`
- Make sure your frontend is served from one of these origins

### Step 7: Restart Everything

1. Stop the backend (Ctrl+C in the terminal)
2. Stop MongoDB: `net stop MongoDB` (if needed)
3. Start MongoDB: `net start MongoDB` (as Administrator)
4. Start backend: `mvn spring-boot:run`
5. Refresh the frontend page

### Step 8: Check Browser Console

Open browser DevTools (F12) and check:
- **Console tab**: Look for detailed error messages
- **Network tab**: 
  - Check if the request is being sent
  - Check the response status code
  - Check if there's a response body

### Still Not Working?

1. Check backend logs for stack traces
2. Verify all dependencies are installed: `mvn clean install`
3. Make sure Java 17+ is installed: `java -version`
4. Try accessing the backend health endpoint (if you add one)

### Quick Test

Run this in browser console after logging in:
```javascript
fetch('http://localhost:8080/api/admin/activities', {
  headers: {
    'Authorization': 'Bearer ' + localStorage.getItem('token')
  }
})
.then(r => r.json())
.then(console.log)
.catch(console.error)
```

This will show you the exact error from the backend.

