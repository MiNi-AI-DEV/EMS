
const API_URL = "http://127.0.0.1:8080/api/auth";


// Get CSRF token

async function getCsrfToken() {

    const response = await fetch(
        `${API_URL}/csrf`,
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


// Secure POST request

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


// Read backend response

async function readResponse(response) {

    const result = await response.text();

    if (!response.ok) {
        throw new Error(result || "Request failed.");
    }

    return result;
}


// Get HTML elements

const forgotPasswordForm =
    document.getElementById("forgotPasswordForm");

const resetPasswordForm =
    document.getElementById("resetPasswordForm");

const message =
    document.getElementById("message");

const resendOtpBtn =
    document.getElementById("resendOtpBtn");

const resendMessage =
    document.getElementById("resendMessage");


// Store student details

let currentRegistrationId = "";
let currentContactNo = "";


// Display messages

function showMessage(text, success = false) {

    message.textContent = text;

    message.style.color = success ? "green" : "red";

}


// Generate OTP

async function requestOTP() {

    const response = await securePost(
        `${API_URL}/forgot-password/request-otp`,
        {
            registrationId: currentRegistrationId,
            contactNo: currentContactNo
        }
    );

    return await readResponse(response);

}


// First OTP request

forgotPasswordForm.addEventListener("submit", async function (event) {

    event.preventDefault();

    currentRegistrationId =
        document.getElementById("registrationId").value.trim();

    currentContactNo =
        document.getElementById("contactNo").value.trim();

    try {

        await requestOTP();

        showMessage(
            "OTP generated successfully. Check the backend console.",
            true
        );

        resetPasswordForm.style.display = "block";

        document.getElementById("registrationId").readOnly = true;

        document.getElementById("contactNo").readOnly = true;

    } catch (error) {

        showMessage(error.message);

    }

});


// Resend OTP

resendOtpBtn.addEventListener("click", async function () {

    resendOtpBtn.disabled = true;

    resendMessage.textContent = "Requesting a new OTP...";

    resendMessage.style.color = "black";

    try {

        await requestOTP();

        resendMessage.textContent =
            "New OTP generated successfully. Check the backend console.";

        resendMessage.style.color = "green";

        document.getElementById("otp").value = "";

    } catch (error) {

        resendMessage.textContent = error.message;

        resendMessage.style.color = "red";

    } finally {

        resendOtpBtn.disabled = false;

    }

});


// Verify OTP and reset password

resetPasswordForm.addEventListener("submit", async function (event) {

    event.preventDefault();

    const otp =
        document.getElementById("otp").value.trim();

    const newPassword =
        document.getElementById("newPassword").value;

    const confirmPassword =
        document.getElementById("confirmPassword").value;

    if (newPassword !== confirmPassword) {

        showMessage(
            "New Password and Confirm Password do not match."
        );

        return;
    }

    if (newPassword.length < 8) {

        showMessage(
            "Password must contain at least 8 characters."
        );

        return;
    }

    try {

        // Verify OTP

        const verifyResponse = await securePost(
            `${API_URL}/forgot-password/verify-otp`,
            {
                registrationId: currentRegistrationId,
                otp: otp
            }
        );

        await readResponse(verifyResponse);


        // Reset password

        const resetResponse = await securePost(
            `${API_URL}/forgot-password/reset`,
            {
                registrationId: currentRegistrationId,
                otp: otp,
                newPassword: newPassword,
                confirmPassword: confirmPassword
            }
        );

        await readResponse(resetResponse);


        showMessage(
            "Password reset successfully! Redirecting to Student Login...",
            true
        );

        resetPasswordForm.reset();

        setTimeout(function () {

            window.location.href = "student-login.html";

        }, 2500);

    } catch (error) {

        showMessage(error.message);

    }

});
