
const API_BASE = "http://127.0.0.1:8080/api/auth";


// Get CSRF token from Spring Security

async function getCsrfToken() {

    const response = await fetch(
        `${API_BASE}/csrf`,
        {
            method: "GET",
            credentials: "include"
        }
    );

    if (!response.ok) {
        throw new Error("Unable to obtain security token.");
    }

    return await response.json();
}


// Send secure POST request

async function securePost(url, data) {

    const csrf = await getCsrfToken();

    return await fetch(url, {
        method: "POST",
        credentials: "include",
        headers: {
            "Content-Type": "application/json",
            [csrf.headerName]: csrf.token
        },
        body: JSON.stringify(data)
    });
}


// Read backend error messages

async function getErrorMessage(response) {

    const contentType = response.headers.get("content-type") || "";

    if (contentType.includes("application/json")) {

        const result = await response.json();

        return result.message ||
            result.detail ||
            result.error ||
            "Request failed.";

    }

    return await response.text() || "Request failed.";
}


// Open Admin or Student Login page

function openLogin(userType) {

    if (userType === "Admin") {
        window.location.href = "admin-login.html";
    }
    else if (userType === "Student") {
        window.location.href = "student-login.html";
    }
}


// Open Student Registration page

function openRegistration() {

    window.location.href = "student-registration.html";

}


// Handle Admin and Student Login

async function handleLogin(event, userType) {

    event.preventDefault();

    if (userType === "Admin") {

        const email = document.getElementById("adminEmail").value;

        alert("Admin login form submitted!\nEmail: " + email);

        return;
    }

    if (userType === "Student") {

        const registrationId =
            document.getElementById("studentId").value.trim();

        const password =
            document.getElementById("studentPassword").value;

        try {

            const response = await securePost(
                `${API_BASE}/login`,
                {
                    registrationId: registrationId,
                    password: password
                }
            );

            if (!response.ok) {
                throw new Error(await getErrorMessage(response));
            }

            const result = await response.json();

            alert(
                "Login Successful!\n\n" +
                "Student Name: " + result.name + "\n" +
                "Registration ID: " + result.registrationId
            );

            // Dashboard redirection will be added
            // after the protected student API is implemented.

        } catch (error) {

            console.error("Login Error:", error);

            alert("Login Failed!\n\n" + error.message);

        }
    }
}


// Handle Student Registration

async function handleRegistration(event) {

    event.preventDefault();

    const password =
        document.getElementById("password").value;

    const confirmPassword =
        document.getElementById("confirmPassword").value;

    if (password !== confirmPassword) {

        alert("Password and Confirm Password do not match.");

        return;
    }

    const studentData = {

        name: document.getElementById("studentName").value.trim(),

        address: document.getElementById("address").value.trim(),

        gender: document.getElementById("gender").value,

        age: Number(document.getElementById("age").value),

        qualification: document.getElementById("qualification").value,

        percentage: Number(document.getElementById("percentage").value),

        contactNo: document.getElementById("contactNo").value.trim(),

        password: password,

        confirmPassword: confirmPassword
    };

    try {

        const response = await securePost(
            `${API_BASE}/register`,
            studentData
        );

        if (!response.ok) {
            throw new Error(await getErrorMessage(response));
        }

        const result = await response.json();

        alert(
            "Student Registration Successful!\n\n" +
            "Registration ID: " + result.registrationId + "\n\n" +
            result.message
        );

        document.querySelector(".registration-form").reset();

    } catch (error) {

        console.error("Registration Error:", error);

        alert(
            "Unable to complete registration.\n\n" +
            error.message +
            "\n\nPlease check whether the Java Spring Boot server is running."
        );

    }
}
