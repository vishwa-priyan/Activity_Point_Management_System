// API Configuration and Utility Functions

const API_BASE_URL = 'http://localhost:8080/api'; // Update with your Spring Boot backend URL

// Activity type to default credit points mapping
const ACTIVITY_CREDIT_POINTS = {
    'Technical Talk': 5,
    'Paper Presenter': 10,
    'Non-Technical Participant': 2,
    'Student Volunteer': 3,
    'Technical Participant': 4,
    'Student Council Member': 5,
    'Office Bearer': 8,
    'Class Representative': 4,
    'Club Member': 3,
    'Organizer': 6,
    'Coordinator': 5,
    'First Place': 15,
    'Second Place': 10,
    'Third Place': 5
};

// Get default credit points for activity type
function getDefaultCreditPoints(activityType) {
    return ACTIVITY_CREDIT_POINTS[activityType] || 0;
}

// API Helper Functions
const api = {
    // Authentication
    async login(userType, username, password) {
        const response = await fetch(`${API_BASE_URL}/auth/login`, {
            method: 'POST',
            headers: {
                'Content-Type': 'application/json'
            },
            body: JSON.stringify({ userType, username, password })
        });
        return handleResponse(response);
    },

    async logout() {
        localStorage.removeItem('token');
        localStorage.removeItem('userType');
        localStorage.removeItem('userData');
        window.location.href = 'index.html';
    },

    // Student APIs
    async getStudentProfile() {
        return await authenticatedFetch(`${API_BASE_URL}/student/profile`);
    },

    async getStudentActivities() {
        return await authenticatedFetch(`${API_BASE_URL}/student/activities`);
    },

    async createActivity(activityData) {
        const formData = new FormData();
        formData.append('activityType', activityData.activityType);
        formData.append('eventName', activityData.eventName);
        formData.append('organizingBody', activityData.organizingBody);
        formData.append('eventDate', activityData.eventDate);
        formData.append('description', activityData.description || '');
        if (activityData.certificate) {
            formData.append('certificate', activityData.certificate);
        }
        if (activityData.creditPoints) {
            formData.append('creditPoints', activityData.creditPoints);
        }

        const token = localStorage.getItem('token');
        const response = await fetch(`${API_BASE_URL}/student/activities`, {
            method: 'POST',
            headers: {
                'Authorization': `Bearer ${token}`
            },
            body: formData
        });
        return handleResponse(response);
    },

    async updateActivity(activityId, activityData) {
        const formData = new FormData();
        formData.append('activityType', activityData.activityType);
        formData.append('eventName', activityData.eventName);
        formData.append('organizingBody', activityData.organizingBody);
        formData.append('eventDate', activityData.eventDate);
        formData.append('description', activityData.description || '');
        if (activityData.certificate) {
            formData.append('certificate', activityData.certificate);
        }
        if (activityData.creditPoints) {
            formData.append('creditPoints', activityData.creditPoints);
        }

        const token = localStorage.getItem('token');
        const response = await fetch(`${API_BASE_URL}/student/activities/${activityId}`, {
            method: 'PUT',
            headers: {
                'Authorization': `Bearer ${token}`
            },
            body: formData
        });
        return handleResponse(response);
    },

    async deleteActivity(activityId) {
        return await authenticatedFetch(`${API_BASE_URL}/student/activities/${activityId}`, {
            method: 'DELETE'
        });
    },

    // Admin APIs
    async getAllActivities(filters = {}) {
        const queryParams = new URLSearchParams();
        if (filters.status) queryParams.append('status', filters.status);
        if (filters.studentReg) queryParams.append('studentReg', filters.studentReg);
        if (filters.activityType) queryParams.append('activityType', filters.activityType);

        const url = `${API_BASE_URL}/admin/activities${queryParams.toString() ? '?' + queryParams.toString() : ''}`;
        return await authenticatedFetch(url);
    },

    async approveActivity(activityId, creditPoints, rejectionReason = '') {
        const token = localStorage.getItem('token');
        const response = await fetch(`${API_BASE_URL}/admin/activities/${activityId}/approve`, {
            method: 'POST',
            headers: {
                'Content-Type': 'application/json',
                'Authorization': `Bearer ${token}`
            },
            body: JSON.stringify({ creditPoints, rejectionReason })
        });
        return handleResponse(response);
    },

    async rejectActivity(activityId, rejectionReason) {
        const token = localStorage.getItem('token');
        const response = await fetch(`${API_BASE_URL}/admin/activities/${activityId}/reject`, {
            method: 'POST',
            headers: {
                'Content-Type': 'application/json',
                'Authorization': `Bearer ${token}`
            },
            body: JSON.stringify({creditPoints: 0, rejectionReason })
        });
        return handleResponse(response);
    },

    async updateActivityCreditPoints(activityId, creditPoints) {
        const token = localStorage.getItem('token');
        const response = await fetch(`${API_BASE_URL}/admin/activities/${activityId}/credit-points`, {
            method: 'PUT',
            headers: {
                'Content-Type': 'application/json',
                'Authorization': `Bearer ${token}`
            },
            body: JSON.stringify({ creditPoints })
        });
        return handleResponse(response);
    },

    // Public APIs
    async getPublicStudentData(regNumber) {
        const response = await fetch(`${API_BASE_URL}/public/student/${regNumber}`);
        return handleResponse(response);
    }
};

// Helper function for authenticated requests
async function authenticatedFetch(url, options = {}) {
    const token = localStorage.getItem('token');
    
    if (!token) {
        throw new Error('No authentication token found. Please login again.');
    }
    
    const defaultOptions = {
        headers: {
            'Content-Type': 'application/json',
            'Authorization': `Bearer ${token}`
        }
    };
    
    try {
        const response = await fetch(url, { ...defaultOptions, ...options });
        return handleResponse(response);
    } catch (error) {
        console.error('Network error:', error);
        if (error.message.includes('Failed to fetch') || error.message.includes('ERR_CONNECTION_RESET')) {
            throw new Error('Cannot connect to server. Please ensure the backend is running on http://localhost:8080');
        }
        throw error;
    }
}

// Handle API response
async function handleResponse(response) {
    if (!response.ok) {
        let errorMessage = 'An error occurred';
        try {
            const error = await response.json();
            errorMessage = error.message || error.error || `HTTP error! status: ${response.status}`;
        } catch (e) {
            errorMessage = `HTTP error! status: ${response.status} - ${response.statusText}`;
        }
        
        // Handle authentication errors
        if (response.status === 401 || response.status === 403) {
            localStorage.removeItem('token');
            localStorage.removeItem('userType');
            localStorage.removeItem('userData');
            window.location.href = 'index.html';
            throw new Error('Session expired. Please login again.');
        }
        
        throw new Error(errorMessage);
    }
    
    // Handle empty responses
    const contentType = response.headers.get('content-type');
    if (contentType && contentType.includes('application/json')) {
        try {
            return await response.json();
        } catch (e) {
            return null;
        }
    }
    return null;
}

// Check authentication
function checkAuth() {
    const token = localStorage.getItem('token');
    const userType = localStorage.getItem('userType');
    
    if (!token || !userType) {
        // Only redirect if we're not already on the login page
        if (!window.location.pathname.includes('index.html') && !window.location.pathname.includes('public-view.html')) {
            window.location.href = 'index.html';
        }
        return false;
    }
    
    return { token, userType };
}

// Format date
function formatDate(dateString) {
    if (!dateString) return '-';
    const date = new Date(dateString);
    return date.toLocaleDateString('en-US', { year: 'numeric', month: 'short', day: 'numeric' });
}

// Get status badge HTML
function getStatusBadge(status) {
    const statusMap = {
        'PENDING': { class: 'bg-warning text-dark', text: 'Pending' },
        'APPROVED': { class: 'bg-success', text: 'Approved' },
        'REJECTED': { class: 'bg-danger', text: 'Rejected' }
    };
    
    const statusInfo = statusMap[status] || { class: 'bg-secondary', text: status };
    return `<span class="badge ${statusInfo.class}">${statusInfo.text}</span>`;
}

