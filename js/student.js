// Student Dashboard JavaScript

let currentActivityId = null;
let studentData = null;

document.addEventListener('DOMContentLoaded', function() {
    // Check authentication
    const auth = checkAuth();
    if (!auth || auth.userType !== 'student') {
        // Only redirect if we're not already on the login page
        if (!window.location.pathname.includes('index.html') && !window.location.pathname.includes('public-view.html')) {
            window.location.href = 'index.html';
        }
        return;
    }

    // Load student data
    loadStudentData();
    loadActivityLogs();

    // Activity type change handler
    const activityTypeSelect = document.getElementById('activityType');
    if (activityTypeSelect) {
        activityTypeSelect.addEventListener('change', function() {
            const selectedType = this.value;
            const creditPointsInput = document.getElementById('creditPoints');
            if (creditPointsInput && selectedType) {
                creditPointsInput.value = getDefaultCreditPoints(selectedType);
            }
        });
    }

    // Certificate preview
    const certificateInput = document.getElementById('certificate');
    if (certificateInput) {
        certificateInput.addEventListener('change', function(e) {
            const file = e.target.files[0];
            if (file) {
                previewCertificate(file);
            }
        });
    }
});

// Load student profile data
async function loadStudentData() {
    try {
        const data = await api.getStudentProfile();
        studentData = data;
        
        document.getElementById('studentName').textContent = data.name || 'Student';
        document.getElementById('studentInfoName').textContent = data.name || '-';
        document.getElementById('studentInfoReg').textContent = data.registrationNumber || '-';
        document.getElementById('studentInfoEmail').textContent = data.email || '-';
        document.getElementById('totalPoints').textContent = data.totalPoints || 0;
    } catch (error) {
        console.error('Error loading student data:', error);
        alert('Error loading student data. Please try again.');
    }
}

// Load activity logs
async function loadActivityLogs() {
    try {
        const activities = await api.getStudentActivities();
        const tableBody = document.getElementById('activityLogsTable');
        
        if (!activities || activities.length === 0) {
            tableBody.innerHTML = '<tr><td colspan="8" class="text-center text-muted">No activities logged yet</td></tr>';
            return;
        }

        tableBody.innerHTML = activities.map(activity => `
            <tr>
                <td>${activity.activityType}</td>
                <td>${activity.eventName}</td>
                <td>${activity.organizingBody}</td>
                <td>${formatDate(activity.eventDate)}</td>
                <td><strong class="text-primary">${activity.creditPoints || 0}</strong></td>
                <td>${getStatusBadge(activity.status)}</td>
                <td>
                    ${activity.certificateUrl ? 
                        `<button class="btn btn-sm btn-outline-primary" onclick="viewCertificate('${activity.certificateUrl}')">
                            <i class="bi bi-eye me-1"></i>View
                        </button>` : 
                        '<span class="text-muted">No certificate</span>'
                    }
                </td>
                <td>
                    ${activity.status === 'PENDING' ? `
                        <button class="btn btn-sm btn-warning me-1" onclick="editActivity('${activity.id}')" title="Edit">
                            <i class="bi bi-pencil"></i>
                        </button>
                        <button class="btn btn-sm btn-danger" onclick="deleteActivity('${activity.id}')" title="Delete">
                            <i class="bi bi-trash"></i>
                        </button>
                    ` : activity.status === 'REJECTED' ? `
                        <span style="color:red">${activity.rejectionReason}</span>
                    ` : `
                        <span class="text-muted">No actions</span>
                    `}
                </td>
            </tr>
        `).join('');
    } catch (error) {
        console.error('Error loading activities:', error);
        document.getElementById('activityLogsTable').innerHTML = 
            '<tr><td colspan="8" class="text-center text-danger">Error loading activities</td></tr>';
    }
}

// Open activity modal for new entry
function openActivityModal() {
    currentActivityId = null;
    document.getElementById('activityModalTitle').textContent = 'Log New Activity';
    document.getElementById('activityForm').reset();
    document.getElementById('certificatePreview').innerHTML = '';
    document.getElementById('creditPoints').value = '';
    document.getElementById('activityId').value = '';
}

// Edit activity
async function editActivity(activityId) {
    try {
        const activities = await api.getStudentActivities();
        const activity = activities.find(a => a.id === activityId);
        
        if (!activity) {
            alert('Activity not found');
            return;
        }

        if (activity.status !== 'PENDING') {
            alert('Only pending activities can be edited');
            return;
        }

        currentActivityId = activityId;
        document.getElementById('activityModalTitle').textContent = 'Edit Activity';
        document.getElementById('activityId').value = activityId;
        document.getElementById('activityType').value = activity.activityType;
        document.getElementById('eventName').value = activity.eventName;
        document.getElementById('organizingBody').value = activity.organizingBody;
        document.getElementById('eventDate').value = activity.eventDate;
        document.getElementById('description').value = activity.description || '';
        document.getElementById('creditPoints').value = activity.creditPoints || getDefaultCreditPoints(activity.activityType);

        // Show certificate if exists
        if (activity.certificateUrl) {
            document.getElementById('certificatePreview').innerHTML = `
                <p class="text-muted">Current certificate: <a href="${activity.certificateUrl}" target="_blank">View</a></p>
                <small class="text-muted">Upload new file to replace</small>
            `;
        }

        const modal = new bootstrap.Modal(document.getElementById('activityModal'));
        modal.show();
    } catch (error) {
        console.error('Error loading activity:', error);
        alert('Error loading activity details');
    }
}

// Submit activity
async function submitActivity() {
    const form = document.getElementById('activityForm');
    
    if (!form.checkValidity()) {
        form.reportValidity();
        return;
    }

    const activityData = {
        activityType: document.getElementById('activityType').value,
        eventName: document.getElementById('eventName').value,
        organizingBody: document.getElementById('organizingBody').value,
        eventDate: document.getElementById('eventDate').value,
        description: document.getElementById('description').value,
        creditPoints: document.getElementById('creditPoints').value || getDefaultCreditPoints(document.getElementById('activityType').value)
    };

    const certificateInput = document.getElementById('certificate');
    if (certificateInput.files.length > 0) {
        activityData.certificate = certificateInput.files[0];
    }

    try {
        if (currentActivityId) {
            await api.updateActivity(currentActivityId, activityData);
            alert('Activity updated successfully!');
        } else {
            await api.createActivity(activityData);
            alert('Activity logged successfully!');
        }

        // Close modal and reload
        const modal = bootstrap.Modal.getInstance(document.getElementById('activityModal'));
        modal.hide();
        loadActivityLogs();
        loadStudentData(); // Reload to update total points
    } catch (error) {
        console.error('Error submitting activity:', error);
        alert('Error submitting activity: ' + error.message);
    }
}

// Delete activity
async function deleteActivity(activityId) {
    if (!confirm('Are you sure you want to delete this activity?')) {
        return;
    }

    try {
        await api.deleteActivity(activityId);
        alert('Activity deleted successfully!');
        loadActivityLogs();
    } catch (error) {
        console.error('Error deleting activity:', error);
        alert('Error deleting activity: ' + error.message);
    }
}

// Preview certificate
function previewCertificate(file) {
    const preview = document.getElementById('certificatePreview');
    preview.innerHTML = '';

    if (file.type.startsWith('image/')) {
        const reader = new FileReader();
        reader.onload = function(e) {
            preview.innerHTML = `<img src="${e.target.result}" alt="Certificate Preview" class="img-thumbnail">`;
        };
        reader.readAsDataURL(file);
    } else if (file.type === 'application/pdf') {
        preview.innerHTML = `<p class="text-muted"><i class="bi bi-file-pdf me-1"></i>PDF file selected: ${file.name}</p>`;
    }
}

// View certificate
function viewCertificate(certificateUrl) {
    const modal = new bootstrap.Modal(document.getElementById('certificateModal'));
    const image = document.getElementById('certificateImage');
    const pdf = document.getElementById('certificatePdf');

    if (certificateUrl.endsWith('.pdf')) {
        image.style.display = 'none';
        pdf.style.display = 'block';
        pdf.src = certificateUrl;
    } else {
        pdf.style.display = 'none';
        image.style.display = 'block';
        image.src = certificateUrl;
    }

    modal.show();
}

// Logout
function logout() {
    api.logout();
}

