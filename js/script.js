
// Open Admin or Student Login page

function openLogin(userType) {

    if (userType === "Admin") {
        window.location.href = "admin-login.html";
    }
    else if (userType === "Student") {
        window.location.href = "student-login.html";
    }
}


// Open New Student Registration page

function openRegistration() {

    window.location.href = "student-registration.html";

}


// Handle Admin and Student Login Form

function handleLogin(event, userType) {

    event.preventDefault();

    if (userType === "Admin") {

        let email = document.getElementById("adminEmail").value;

        alert("Admin login form submitted!\nEmail: " + email);

    }

    else if (userType === "Student") {

        let registrationId = document.getElementById("studentId").value;

        alert("Student login form submitted!\nRegistration ID: " + registrationId);

    }

}


// Handle Student Registration

async function handleRegistration(event) {

    event.preventDefault();

    const password = document.getElementById("password").value;

    const confirmPassword = document.getElementById("confirmPassword").value;

    // Check password confirmation

    if (password !== confirmPassword) {

        alert("Password and Confirm Password do not match.");

        return;

    }

    // Collect student details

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

        // Send student details to Java Spring Boot backend

        const response = await fetch(
            "http://localhost:8080/api/auth/register",
            {

                method: "POST",

                headers: {
                    "Content-Type": "application/json"
                },

                body: JSON.stringify(studentData)

            }
        );


        // Read backend response

        const result = await response.json();


        if (!response.ok) {

            throw new Error(
                result.message || result.detail || result.error ||
                "Registration failed. Please check your details."
            );

        }


        // Display successful registration

        alert(

            "Student Registration Successful!\n\n" +

            "Registration ID: " + result.registrationId + "\n\n" +

            result.message

        );


        // Reset registration form

        document.querySelector(".registration-form").reset();


    }

    catch (error) {

        console.error("Registration Error:", error);

        alert(
            "Unable to complete registration.\n\n" +
            error.message +
            "\n\nPlease check whether the Java Spring Boot server is running."
        );

    }

}
