// Admin Dashboard JavaScript

let currentActivityId = null;
let currentCertificateUrl = null;

document.addEventListener('DOMContentLoaded', function() {
    // Check authentication
    const auth = checkAuth();
    if (!auth || auth.userType !== 'admin') {
        window.location.href = 'index.html';
        return;
    }

    // Load activity logs
    loadActivityLogs();

    // Status change handler
    const adminStatusSelect = document.getElementById('adminStatus');
    if (adminStatusSelect) {
        adminStatusSelect.addEventListener('change', function() {
            const rejectionReasonSection = document.getElementById('rejectionReasonSection');
            if (this.value === 'REJECTED') {
                rejectionReasonSection.style.display = 'block';
            } else {
                rejectionReasonSection.style.display = 'none';
            }
        });
    }
});

// Load activity logs with filters
async function loadActivityLogs() {
    const tableBody = document.getElementById('adminActivityLogsTable');
    
    try {
        // Show loading state
        tableBody.innerHTML = '<tr><td colspan="9" class="text-center text-muted">Loading...</td></tr>';
        
        const filters = {
            status: document.getElementById('filterStatus')?.value || '',
            studentReg: document.getElementById('filterStudent')?.value || '',
            activityType: document.getElementById('filterActivityType')?.value || ''
        };

        console.log('Loading activities with filters:', filters);
        const activities = await api.getAllActivities(filters);
        console.log('Activities loaded:', activities);
        
        // Update statistics
        updateStatistics(activities);

        if (!activities || activities.length === 0) {
            tableBody.innerHTML = '<tr><td colspan="9" class="text-center text-muted">No activities found</td></tr>';
            return;
        }

        tableBody.innerHTML = activities.map(activity => `
            <tr>
                <td>${activity.studentName || '-'}</td>
                <td>${activity.studentRegNumber || '-'}</td>
                <td>${activity.activityType}</td>
                <td>${activity.eventName}</td>
                <td>${activity.organizingBody}</td>
                <td>${formatDate(activity.eventDate)}</td>
                <td><strong class="text-primary">${activity.creditPoints || 0}</strong></td>
                <td>${getStatusBadge(activity.status)}</td>
                <td>
                    <button class="btn btn-sm btn-primary" onclick="viewActivityDetails('${activity.id}')" title="View Details">
                        <i class="bi bi-eye me-1"></i>View
                    </button>
                </td>
            </tr>
        `).join('');
    } catch (error) {
        console.error('Error loading activities:', error);
        const errorMessage = error.message || 'Error loading activities';
        tableBody.innerHTML = `
            <tr>
                <td colspan="9" class="text-center text-danger">
                    <div class="alert alert-danger" role="alert">
                        <strong>Error:</strong> ${errorMessage}
                        <br><small>Please check if the backend server is running and you are logged in.</small>
                    </div>
                </td>
            </tr>
        `;
    }
}

// Update statistics
function updateStatistics(activities) {
    const pending = activities.filter(a => a.status === 'PENDING').length;
    const approved = activities.filter(a => a.status === 'APPROVED').length;
    const rejected = activities.filter(a => a.status === 'REJECTED').length;

    document.getElementById('pendingCount').textContent = pending;
    document.getElementById('approvedCount').textContent = approved;
    document.getElementById('rejectedCount').textContent = rejected;
}

// View activity details
async function viewActivityDetails(activityId) {
    try {
        const activities = await api.getAllActivities({});
        const activity = activities.find(a => a.id === activityId);
        
        if (!activity) {
            alert('Activity not found');
            return;
        }

        currentActivityId = activityId;
        currentCertificateUrl = activity.certificateUrl;

        // Populate form
        document.getElementById('adminActivityId').value = activityId;
        document.getElementById('detailStudentName').textContent = activity.studentName || '-';
        document.getElementById('detailRegNumber').textContent = activity.studentRegNumber || '-';
        document.getElementById('detailActivityType').value = activity.activityType;
        document.getElementById('detailEventName').value = activity.eventName;
        document.getElementById('detailOrganizingBody').value = activity.organizingBody;
        document.getElementById('detailEventDate').value = activity.eventDate;
        document.getElementById('detailDescription').value = activity.description || '';
        document.getElementById('adminCreditPoints').value = activity.creditPoints || getDefaultCreditPoints(activity.activityType);
        document.getElementById('adminStatus').value = activity.status;

        // Show certificate preview
        const certificatePreview = document.getElementById('detailCertificatePreview');
        if (activity.certificateUrl) {
            if (activity.certificateUrl.endsWith('.pdf')) {
                certificatePreview.innerHTML = `
                    <p class="text-muted"><i class="bi bi-file-pdf me-1"></i>Certificate PDF available</p>
                `;
            } else {
                certificatePreview.innerHTML = `
                    <img src="${activity.certificateUrl}" alt="Certificate" class="img-thumbnail" style="max-width: 200px;">
                `;
            }
        } else {
            certificatePreview.innerHTML = '<p class="text-muted">No certificate uploaded</p>';
        }

        // Show/hide rejection reason section
        const rejectionReasonSection = document.getElementById('rejectionReasonSection');
        if (activity.status === 'REJECTED') {
            rejectionReasonSection.style.display = 'block';
            document.getElementById('rejectionReason').value = activity.rejectionReason || '';
        } else {
            rejectionReasonSection.style.display = 'none';
        }

        const modal = new bootstrap.Modal(document.getElementById('activityDetailsModal'));
        modal.show();
    } catch (error) {
        console.error('Error loading activity details:', error);
        alert('Error loading activity details');
    }
}

// Approve activity
async function approveActivity() {
    if (!currentActivityId) return;

    const creditPoints = parseFloat(document.getElementById('adminCreditPoints').value);
    if (isNaN(creditPoints) || creditPoints < 0) {
        alert('Please enter a valid credit points value');
        return;
    }

    if (!confirm(`Approve this activity with ${creditPoints} credit points?`)) {
        return;
    }

    try {
        await api.approveActivity(currentActivityId, creditPoints);
        alert('Activity approved successfully!');
        
        const modal = bootstrap.Modal.getInstance(document.getElementById('activityDetailsModal'));
        modal.hide();
        
        loadActivityLogs();
    } catch (error) {
        console.error('Error approving activity:', error);
        alert('Error approving activity: ' + error.message);
    }
}

// Reject activity
async function rejectActivity() {
    if (!currentActivityId) return;

    const rejectionReason = document.getElementById('rejectionReason').value.trim();
    if (!rejectionReason) {
        alert('Please provide a reason for rejection');
        document.getElementById('rejectionReason').focus();
        return;
    }

    if (!confirm('Are you sure you want to reject this activity?')) {
        return;
    }

    try {
        await api.rejectActivity(currentActivityId, rejectionReason);
        alert('Activity rejected successfully!');
        
        const modal = bootstrap.Modal.getInstance(document.getElementById('activityDetailsModal'));
        modal.hide();
        
        loadActivityLogs();
    } catch (error) {
        console.error('Error rejecting activity:', error);
        alert('Error rejecting activity: ' + error.message);
    }
}

// View certificate
function viewCertificate() {
    if (!currentCertificateUrl) {
        alert('No certificate available');
        return;
    }

    const modal = new bootstrap.Modal(document.getElementById('certificateModal'));
    const image = document.getElementById('certificateImage');
    const pdf = document.getElementById('certificatePdf');

    if (currentCertificateUrl.endsWith('.pdf')) {
        image.style.display = 'none';
        pdf.style.display = 'block';
        pdf.src = currentCertificateUrl;
    } else {
        pdf.style.display = 'none';
        image.style.display = 'block';
        image.src = currentCertificateUrl;
    }

    modal.show();
}

// Debounce for student filter input
let filterTimeout;
function debounceFilter() {
    clearTimeout(filterTimeout);
    filterTimeout = setTimeout(() => {
        loadActivityLogs();
    }, 500); // Wait 500ms after user stops typing
}

// Reset filters
function resetFilters() {
    document.getElementById('filterStatus').value = '';
    document.getElementById('filterStudent').value = '';
    document.getElementById('filterActivityType').value = '';
    loadActivityLogs();
}

// Logout
function logout() {
    api.logout();
}

