document.addEventListener("DOMContentLoaded", () => {

    const userForm = document.getElementById("loginForm");
    if (userForm) {
        userForm.addEventListener("submit", e => {
            e.preventDefault();
            loginUser();
        });
    }

    const adminForm = document.getElementById("adminLoginForm");
    if (adminForm) {
        adminForm.addEventListener("submit", e => {
            e.preventDefault();
            loginAdmin();
        });
    }
});

function loginUser() {
    const credentials = getCredentials();

    loginUserApi(credentials)
        .then(data => {
            console.log("LOGIN RESPONSE:", data);
            sessionStorage.setItem("userId", data.userId);
            sessionStorage.setItem("role", "USER");
            window.location.href = "account-select.html";
        })
        .catch(err => showAuthError(err.message));
}

function loginAdmin() {
    const credentials = getCredentials();

    loginAdminApi(credentials)
        .then(data => {
            sessionStorage.setItem("adminId", data.adminId);
            sessionStorage.setItem("role", "ADMIN");
            window.location.href = "admin-dashboard.html";
        })
        .catch(err => showAuthError(err.message));
}

function getCredentials() {
    return {
        email: document.getElementById("email").value,  
        password: document.getElementById("password").value
    };
}

function showAuthError(msg) {
    const message = document.getElementById("message");
    message.style.color = "red";
    showToast(msg, "error");
}

function logout() {
    sessionStorage.clear();
    window.location.href = "../../index.html";
}

function requireLogin() {
    const role = sessionStorage.getItem("role");

    if (!role) {
        window.location.href = "../../index.html";
    }
}

function requireAdmin() {
    requireLogin();

    if (sessionStorage.getItem("role") !== "ADMIN") {
        logout();
    }
}
