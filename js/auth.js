// Authentication JavaScript

document.addEventListener('DOMContentLoaded', function() {
    const loginForm = document.getElementById('loginForm');
    const loginError = document.getElementById('loginError');

    if (loginForm) {
        loginForm.addEventListener('submit', async function(e) {
            e.preventDefault();
            
            const userType = document.getElementById('userType').value;
            const username = document.getElementById('username').value;
            const password = document.getElementById('password').value;

            // Hide previous errors
            loginError.classList.add('d-none');

            try {
                const response = await api.login(userType, username, password);
                
                // Store token and user data
                localStorage.setItem('token', response.token);
                localStorage.setItem('userType', userType);
                localStorage.setItem('userData', JSON.stringify(response.user));

                // Redirect based on user type
                if (userType === 'admin') {
                    window.location.href = 'admin-dashboard.html';
                } else if (userType === 'student') {
                    window.location.href = 'student-dashboard.html';
                }
            } catch (error) {
                loginError.textContent = error.message || 'Invalid credentials. Please try again.';
                loginError.classList.remove('d-none');
            }
        });
    }
});

// Logout function
function logout() {
    api.logout();
}

