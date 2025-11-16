// Public View JavaScript

document.addEventListener('DOMContentLoaded', function() {
    const searchForm = document.getElementById('searchForm');
    const errorAlert = document.getElementById('errorAlert');

    if (searchForm) {
        searchForm.addEventListener('submit', async function(e) {
            e.preventDefault();
            
            const regNumber = document.getElementById('regNumber').value.trim();
            
            if (!regNumber) {
                showError('Please enter a registration number');
                return;
            }

            // Hide previous errors
            errorAlert.classList.add('d-none');

            try {
                await loadStudentData(regNumber);
            } catch (error) {
                showError(error.message || 'Student not found. Please check the registration number.');
            }
        });
    }
});

// Load student data
async function loadStudentData(regNumber) {
    try {
        const data = await api.getPublicStudentData(regNumber);
        
        // Show student info section
        document.getElementById('studentInfoSection').classList.remove('d-none');
        
        // Populate student info
        document.getElementById('publicStudentName').textContent = data.name || '-';
        document.getElementById('publicRegNumber').textContent = data.registrationNumber || '-';
        document.getElementById('publicTotalPoints').textContent = data.totalPoints || 0;
        
        // Populate activity logs
        const tableBody = document.getElementById('publicActivityLogsTable');
        
        if (!data.activities || data.activities.length === 0) {
            tableBody.innerHTML = '<tr><td colspan="6" class="text-center text-muted">No activities found</td></tr>';
            return;
        }

        // Only show approved activities in public view
        const approvedActivities = data.activities.filter(a => a.status === 'APPROVED');
        
        if (approvedActivities.length === 0) {
            tableBody.innerHTML = '<tr><td colspan="6" class="text-center text-muted">No approved activities found</td></tr>';
            return;
        }

        tableBody.innerHTML = approvedActivities.map(activity => `
            <tr>
                <td>${activity.activityType}</td>
                <td>${activity.eventName}</td>
                <td>${activity.organizingBody}</td>
                <td>${formatDate(activity.eventDate)}</td>
                <td><strong class="text-primary">${activity.creditPoints || 0}</strong></td>
                <td>${getStatusBadge(activity.status)}</td>
            </tr>
        `).join('');

        // Scroll to results
        document.getElementById('studentInfoSection').scrollIntoView({ behavior: 'smooth', block: 'start' });
    } catch (error) {
        throw error;
    }
}

// Show error message
function showError(message) {
    const errorAlert = document.getElementById('errorAlert');
    errorAlert.textContent = message;
    errorAlert.classList.remove('d-none');
    
    // Hide student info section on error
    document.getElementById('studentInfoSection').classList.add('d-none');
}

