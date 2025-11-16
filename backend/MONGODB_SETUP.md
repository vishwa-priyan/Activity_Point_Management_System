# MongoDB Setup Guide for Windows

## Option 1: Install MongoDB Community Server (Recommended)

### Step 1: Download MongoDB
1. Go to https://www.mongodb.com/try/download/community
2. Select:
   - Version: Latest (7.0 or 6.0)
   - Platform: Windows
   - Package: MSI
3. Click Download

### Step 2: Install MongoDB
1. Run the downloaded MSI installer
2. Choose "Complete" installation
3. **Important**: Check "Install MongoDB as a Service"
4. Select "Run service as Network Service user"
5. Check "Install MongoDB Compass" (optional GUI tool)
6. Click Install

### Step 3: Verify Installation
Open a new **Administrator** PowerShell or Command Prompt and run:
```powershell
# Check if MongoDB service is running
Get-Service MongoDB

# Or start it if it's stopped
net start MongoDB
```

### Step 4: Verify MongoDB is Running
```powershell
# Test connection
mongosh
# or
mongo
```

If you see the MongoDB shell, you're all set!

## Option 2: Use MongoDB Atlas (Cloud - No Installation Required)

If you don't want to install MongoDB locally, you can use MongoDB Atlas (free tier available):

1. Go to https://www.mongodb.com/cloud/atlas/register
2. Sign up for a free account
3. Create a free cluster (M0 - Free tier)
4. Get your connection string
5. Update `application.properties`:

```properties
# Replace with your Atlas connection string
spring.data.mongodb.uri=mongodb+srv://username:password@cluster0.xxxxx.mongodb.net/activity_points_db?retryWrites=true&w=majority
```

## Option 3: Use Docker (If You Have Docker Installed)

```bash
# Pull MongoDB image
docker pull mongo:latest

# Run MongoDB container
docker run -d -p 27017:27017 --name mongodb -e MONGO_INITDB_ROOT_USERNAME=admin -e MONGO_INITDB_ROOT_PASSWORD=password mongo

# Or without authentication
docker run -d -p 27017:27017 --name mongodb mongo
```

Then update `application.properties`:
```properties
spring.data.mongodb.uri=mongodb://localhost:27017/activity_points_db
```

## Option 4: Manual Start (If MongoDB is Installed but Not as Service)

If MongoDB is installed but not running as a service:

1. Find MongoDB installation directory (usually `C:\Program Files\MongoDB\Server\7.0\bin`)
2. Create data directory: `C:\data\db` (or any path you prefer)
3. Open Command Prompt or PowerShell as Administrator
4. Run:
```bash
"C:\Program Files\MongoDB\Server\7.0\bin\mongod.exe" --dbpath="C:\data\db"
```

## Troubleshooting

### "Access is denied" Error
- Run PowerShell or Command Prompt **as Administrator**
- Right-click on PowerShell/CMD → "Run as administrator"

### MongoDB Service Not Found
- MongoDB might not be installed as a service
- Reinstall MongoDB and make sure to check "Install MongoDB as a Service"
- Or use Option 4 (Manual Start)

### Port 27017 Already in Use
- Another MongoDB instance might be running
- Check: `netstat -ano | findstr :27017`
- Stop the process or use a different port

### Cannot Connect to MongoDB
1. Check if MongoDB is running: `Get-Service MongoDB`
2. Check if port 27017 is open: `netstat -ano | findstr :27017`
3. Check MongoDB logs (usually in `C:\Program Files\MongoDB\Server\7.0\log\`)

## Quick Start Commands

### Start MongoDB Service (Run as Administrator)
```powershell
net start MongoDB
```

### Stop MongoDB Service
```powershell
net stop MongoDB
```

### Check MongoDB Status
```powershell
Get-Service MongoDB
```

### Connect to MongoDB Shell
```bash
mongosh
# or
mongo
```

## For This Project

Once MongoDB is running, your Spring Boot application will automatically connect to:
- **Local MongoDB**: `mongodb://localhost:27017/activity_points_db`
- **MongoDB Atlas**: Use your Atlas connection string in `application.properties`

No additional configuration needed if using local MongoDB with default settings!

