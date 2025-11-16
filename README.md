# Activity Point Management System - Frontend

A comprehensive frontend application for managing student activity points with separate interfaces for students, administrators, and public viewing.

## Features

### Student Dashboard
- View personal information (name, registration number, email)
- Display total activity points earned
- Log new activities with the following types:
  - Technical Talk
  - Paper Presenter
  - Non-Technical Participant
  - Student Volunteer
  - Technical Participant
  - Student Council Member
  - Office Bearer
  - Class Representative
  - Club Member
  - Organizer
  - Coordinator
  - First Place
  - Second Place
  - Third Place
- Upload certificates (images or PDFs)
- View activity status (Pending/Approved/Rejected)
- Edit and delete pending activities (CRUD operations)
- View credit points for each activity

### Admin Dashboard
- View all student activity logs
- Filter activities by status, student, or activity type
- View activity statistics (Pending/Approved/Rejected counts)
- Verify certificates and event details
- Approve or reject activity logs
- Manually override credit points for activities
- View detailed activity information

### Public View
- Search for students by registration number
- View student's total activity points
- View approved activities only
- No login required

## Technology Stack

- **HTML5** - Structure
- **CSS3** - Styling with custom styles
- **Bootstrap 5.3.0** - UI framework
- **Bootstrap Icons** - Icon library
- **JavaScript (ES6+)** - Interactivity and API calls

## Project Structure

```
.
├── index.html              # Login page
├── student-dashboard.html  # Student interface
├── admin-dashboard.html    # Admin interface
├── public-view.html        # Public search interface
├── css/
│   └── style.css          # Custom styles
├── js/
│   ├── api.js             # API configuration and utilities
│   ├── auth.js            # Authentication logic
│   ├── student.js         # Student dashboard functionality
│   ├── admin.js           # Admin dashboard functionality
│   └── public.js          # Public view functionality
└── README.md              # This file
```

## Setup Instructions

1. **Clone or download the project files**

2. **Update API Configuration**
   - Open `js/api.js`
   - Update the `API_BASE_URL` constant with your Spring Boot backend URL:
   ```javascript
   const API_BASE_URL = 'http://localhost:8080/api';
   ```

3. **Serve the files**
   - You can use any static file server
   - For development, you can use:
     - Python: `python -m http.server 8000`
     - Node.js: `npx http-server`
     - VS Code Live Server extension
     - Or simply open the HTML files directly in a browser (some features may not work due to CORS)

4. **Backend Requirements**
   The frontend expects the following API endpoints:

   **Authentication:**
   - `POST /api/auth/login` - Login endpoint

   **Student APIs:**
   - `GET /api/student/profile` - Get student profile
   - `GET /api/student/activities` - Get student activities
   - `POST /api/student/activities` - Create new activity
   - `PUT /api/student/activities/{id}` - Update activity
   - `DELETE /api/student/activities/{id}` - Delete activity

   **Admin APIs:**
   - `GET /api/admin/activities` - Get all activities (with filters)
   - `POST /api/admin/activities/{id}/approve` - Approve activity
   - `POST /api/admin/activities/{id}/reject` - Reject activity
   - `PUT /api/admin/activities/{id}/credit-points` - Update credit points

   **Public APIs:**
   - `GET /api/public/student/{regNumber}` - Get public student data

## Default Credit Points

The system includes default credit points for each activity type:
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

Admins can override these values when approving activities.

## Authentication

- Authentication tokens are stored in `localStorage`
- Token is sent with each API request in the `Authorization` header
- If token is missing or invalid, users are redirected to the login page

## Browser Compatibility

- Modern browsers (Chrome, Firefox, Safari, Edge)
- ES6+ JavaScript features are used
- Bootstrap 5.3.0 requires modern browser support

## Notes

- The frontend uses mock API calls structure. You'll need to implement the actual Spring Boot backend endpoints.
- Certificate uploads use FormData for multipart/form-data requests.
- All dates are formatted using JavaScript's Date API
- Status badges are color-coded: Yellow (Pending), Green (Approved), Red (Rejected).

## Future Enhancements

- Add pagination for large activity lists
- Implement real-time notifications
- Add export functionality (PDF/Excel)
- Enhance mobile responsiveness
- Add activity analytics and charts

