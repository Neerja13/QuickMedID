// API Base URL
const API_BASE_URL = '/api/auth';

// DOM Elements
const loginForm = document.getElementById('loginForm');
const registerForm = document.getElementById('registerForm');
const messageDiv = document.getElementById('message');

// Show/Hide Forms
function showForm(formType) {
    const loginBtn = document.querySelector('.toggle-btn:first-child');
    const registerBtn = document.querySelector('.toggle-btn:last-child');
    
    if (formType === 'login') {
        loginForm.style.display = 'flex';
        registerForm.style.display = 'none';
        loginBtn.classList.add('active');
        registerBtn.classList.remove('active');
    } else {
        loginForm.style.display = 'none';
        registerForm.style.display = 'flex';
        registerBtn.classList.add('active');
        loginBtn.classList.remove('active');
    }
    
    // Clear any existing messages
    hideMessage();
}

// Show Message
function showMessage(message, type = 'success') {
    messageDiv.textContent = message;
    messageDiv.className = `message ${type}`;
    messageDiv.style.display = 'block';
    
    // Auto-hide success messages after 5 seconds
    if (type === 'success') {
        setTimeout(() => {
            hideMessage();
        }, 5000);
    }
}

// Hide Message
function hideMessage() {
    messageDiv.style.display = 'none';
    messageDiv.textContent = '';
    messageDiv.className = 'message';
}

// Set Loading State
function setLoading(button, isLoading) {
    if (isLoading) {
        button.classList.add('loading');
        button.disabled = true;
        button.textContent = button.textContent.replace('Login', 'Logging in...').replace('Register', 'Registering...');
    } else {
        button.classList.remove('loading');
        button.disabled = false;
        button.textContent = button.textContent.replace('Logging in...', 'Login').replace('Registering...', 'Register');
    }
}

// API Call Function
async function makeApiCall(url, data) {
    try {
        console.log('Making API call to:', url, 'with data:', data);
        
        const response = await fetch(url, {
            method: 'POST',
            headers: {
                'Content-Type': 'application/json',
            },
            body: JSON.stringify(data)
        });
        
        console.log('Response status:', response.status);
        console.log('Response headers:', response.headers);
        
        // Check if response has content
        const contentType = response.headers.get('content-type');
        if (!contentType || !contentType.includes('application/json')) {
            const text = await response.text();
            console.log('Non-JSON response:', text);
            throw new Error(`Server returned non-JSON response: ${response.status} ${response.statusText}`);
        }
        
        const result = await response.json();
        console.log('Response data:', result);
        
        if (!response.ok) {
            throw new Error(result.message || `Request failed with status ${response.status}`);
        }
        
        return result;
    } catch (error) {
        console.error('API call error:', error);
        if (error.name === 'TypeError' && error.message.includes('JSON')) {
            throw new Error('Server returned invalid response. Please check if the backend is running.');
        }
        throw new Error(error.message || 'Network error occurred');
    }
}

// Handle Login Form Submission
loginForm.addEventListener('submit', async (e) => {
    e.preventDefault();
    
    const submitBtn = loginForm.querySelector('.submit-btn');
    const email = document.getElementById('loginEmail').value.trim();
    const password = document.getElementById('loginPassword').value;
    
    // Basic validation
    if (!email || !password) {
        showMessage('Please fill in all fields', 'error');
        return;
    }
    
    if (!isValidEmail(email)) {
        showMessage('Please enter a valid email address', 'error');
        return;
    }
    
    setLoading(submitBtn, true);
    hideMessage();
    
    try {
        const response = await makeApiCall(`${API_BASE_URL}/login`, {
            email: email,
            password: password
        });
        
        if (response.success) {
            showMessage(`Welcome back, ${response.user.name}! Redirecting to dashboard...`, 'success');
            
            // Clear form
            loginForm.reset();
            
            // Display user info
            console.log('User Info:', response.user);
            
            // Redirect to dashboard after a short delay
            setTimeout(() => {
                window.location.href = '/dashboard';
            }, 2000);
            
        } else {
            showMessage(response.message || 'Login failed', 'error');
        }
    } catch (error) {
        console.error('Login error:', error);
        showMessage(error.message || 'Login failed. Please try again.', 'error');
    } finally {
        setLoading(submitBtn, false);
    }
});

// Handle Register Form Submission
registerForm.addEventListener('submit', async (e) => {
    e.preventDefault();
    
    const submitBtn = registerForm.querySelector('.submit-btn');
    const name = document.getElementById('registerName').value.trim();
    const email = document.getElementById('registerEmail').value.trim();
    const password = document.getElementById('registerPassword').value;
    
    // Basic validation
    if (!name || !email || !password) {
        showMessage('Please fill in all fields', 'error');
        return;
    }
    
    if (!isValidEmail(email)) {
        showMessage('Please enter a valid email address', 'error');
        return;
    }
    
    if (password.length < 6) {
        showMessage('Password must be at least 6 characters long', 'error');
        return;
    }
    
    if (name.length < 2) {
        showMessage('Name must be at least 2 characters long', 'error');
        return;
    }
    
    setLoading(submitBtn, true);
    hideMessage();
    
    try {
        const response = await makeApiCall(`${API_BASE_URL}/register`, {
            name: name,
            email: email,
            password: password
        });
        
        if (response.success) {
            showMessage(`Registration successful! Welcome, ${response.user.name}! Redirecting to login...`, 'success');
            // Clear form
            registerForm.reset();
            
            // Switch to login form
            setTimeout(() => {
                showForm('login');
            }, 2000);
            
            // Display user info
            console.log('User Info:', response.user);
        } else {
            showMessage(response.message || 'Registration failed', 'error');
        }
    } catch (error) {
        console.error('Registration error:', error);
        showMessage(error.message || 'Registration failed. Please try again.', 'error');
    } finally {
        setLoading(submitBtn, false);
    }
});

// Email Validation Function
function isValidEmail(email) {
    const emailRegex = /^[^\s@]+@[^\s@]+\.[^\s@]+$/;
    return emailRegex.test(email);
}

// Initialize the page
document.addEventListener('DOMContentLoaded', () => {
    // Show login form by default
    showForm('login');
    
    // Add input event listeners for real-time validation
    const inputs = document.querySelectorAll('input');
    inputs.forEach(input => {
        input.addEventListener('input', () => {
            // Clear error messages when user starts typing
            if (messageDiv.classList.contains('error')) {
                hideMessage();
            }
        });
    });
});

// Health check on page load
window.addEventListener('load', async () => {
    try {
        console.log('Checking backend health...');
        const response = await fetch(`${API_BASE_URL}/health`);
        if (response.ok) {
            const text = await response.text();
            console.log('Backend is running successfully:', text);
        } else {
            console.warn('Backend health check failed:', response.status, response.statusText);
        }
    } catch (error) {
        console.warn('Backend health check failed:', error.message);
        showMessage('Warning: Backend server may not be running. Please ensure the Spring Boot application is started.', 'error');
    }
}); 