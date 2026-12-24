
const STUDENT_API = "http://127.0.0.1:8080/api/student";

// Load Student Dashboard

async function loadDashboard() {

    try {

        const response = await fetch(`${STUDENT_API}/me`, {
            method: "GET",
            credentials: "include"
        });

        // Check authentication

        if (response.status === 401 || response.status === 403) {

            alert("Please log in to access your dashboard.");

            window.location.replace("student-login.html");

            return;
        }

        if (!response.ok) {
            throw new Error("Unable to load dashboard.");
        }

        // Read student information

        const student = await response.json();

        // Display student information

        document.getElementById("studentName").textContent =
            student.name;

        document.getElementById("registrationId").textContent =
            student.registrationId;

        document.getElementById("dashboardMessage").textContent =
            student.message;

    } catch (error) {

        console.error("Dashboard Error:", error);

        document.getElementById("dashboardMessage").textContent =
            "Unable to load dashboard. Please try again.";

    }
}

// Load dashboard when the page opens

document.addEventListener("DOMContentLoaded", loadDashboard);

// =====================================
// STUDENT LOGOUT
// =====================================

async function logoutStudent() {

    try {

        // Get CSRF token

        const csrfResponse = await fetch(
            "http://127.0.0.1:8080/api/auth/csrf",
            {
                method: "GET",
                credentials: "include"
            }
        );

        if (!csrfResponse.ok) {
            throw new Error("Unable to obtain security token.");
        }

        const csrf = await csrfResponse.json();

        // Send logout request

        const logoutResponse = await fetch(
            "http://127.0.0.1:8080/api/auth/logout",
            {
                method: "POST",
                credentials: "include",
                headers: {
                    [csrf.headerName]: csrf.token
                }
            }
        );

        if (!logoutResponse.ok) {
            throw new Error("Logout failed. Please try again.");
        }

        alert("You have logged out successfully!");

        window.location.replace("student-login.html");

    } catch (error) {

        console.error("Logout Error:", error);

        alert(error.message);

    }
}


// Attach logout button event

document.getElementById("logoutBtn").addEventListener(
    "click",
    logoutStudent
);
