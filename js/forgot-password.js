
const API_URL = "http://localhost:8080/api/auth";

// Get HTML elements
const forgotPasswordForm = document.getElementById("forgotPasswordForm");
const resetPasswordForm = document.getElementById("resetPasswordForm");
const message = document.getElementById("message");
const resendOtpBtn = document.getElementById("resendOtpBtn");
const resendMessage = document.getElementById("resendMessage");

// Store student details
let currentRegistrationId = "";
let currentContactNo = "";

// Display main messages
function showMessage(text, success = false) {
    message.textContent = text;
    message.style.color = success ? "green" : "red";
}

// Generate OTP
async function requestOTP() {

    const response = await fetch(
        `${API_URL}/forgot-password/request-otp`,
        {
            method: "POST",
            headers: {
                "Content-Type": "application/json"
            },
            body: JSON.stringify({
                registrationId: currentRegistrationId,
                contactNo: currentContactNo
            })
        }
    );

    const result = await response.text();

    if (!response.ok) {
        throw new Error(result || "Unable to generate OTP.");
    }

    return result;
}


// First OTP Request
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

        // Clear the previous OTP field
        document.getElementById("otp").value = "";

    } catch (error) {

        resendMessage.textContent = error.message;
        resendMessage.style.color = "red";

    } finally {

        resendOtpBtn.disabled = false;

    }

});


// Verify OTP and Reset Password
resetPasswordForm.addEventListener("submit", async function (event) {

    event.preventDefault();

    const otp = document.getElementById("otp").value.trim();

    const newPassword =
        document.getElementById("newPassword").value;

    const confirmPassword =
        document.getElementById("confirmPassword").value;

    if (newPassword !== confirmPassword) {
        showMessage("New Password and Confirm Password do not match.");
        return;
    }

    if (newPassword.length < 8) {
        showMessage("Password must contain at least 8 characters.");
        return;
    }

    try {

        // Verify OTP
        const verifyResponse = await fetch(
            `${API_URL}/forgot-password/verify-otp`,
            {
                method: "POST",
                headers: {
                    "Content-Type": "application/json"
                },
                body: JSON.stringify({
                    registrationId: currentRegistrationId,
                    otp: otp
                })
            }
        );

        const verifyResult = await verifyResponse.text();

        if (!verifyResponse.ok) {
            throw new Error(verifyResult || "OTP verification failed.");
        }

        // Reset password
        const resetResponse = await fetch(
            `${API_URL}/forgot-password/reset`,
            {
                method: "POST",
                headers: {
                    "Content-Type": "application/json"
                },
                body: JSON.stringify({
                    registrationId: currentRegistrationId,
                    otp: otp,
                    newPassword: newPassword,
                    confirmPassword: confirmPassword
                })
            }
        );

        const resetResult = await resetResponse.text();

        if (!resetResponse.ok) {
            throw new Error(resetResult || "Password reset failed.");
        }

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
