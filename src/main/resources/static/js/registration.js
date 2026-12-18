/* ==========================================
   QA ACCOUNT CENTER - REGISTRATION
   ========================================== */

document.addEventListener("DOMContentLoaded", () => {

    // Form elements
    const form = document.getElementById("registrationForm");
    const firstName = document.getElementById("firstName");
    const lastName = document.getElementById("lastName");
    const email = document.getElementById("email");
    const team = document.getElementById("team");
    const reason = document.getElementById("reason");

    // Button and feedback elements
    const submitButton = document.getElementById("registerButton");
    const emailError = document.getElementById("emailError");

    if (
        !form ||
        !firstName ||
        !lastName ||
        !email ||
        !submitButton ||
        !emailError
    ) {
        return;
    }

    /* ==========================================
       VALIDATION HELPERS
       ========================================== */

    const bellEmailPattern = /^[^\s@]+@bell\.ca$/i;

    function setInvalid(input, invalid) {
        input.classList.toggle("invalid", invalid);
        input.setAttribute("aria-invalid", String(invalid));
    }

    function validateRequiredName(input) {
        const value = input.value.trim();
        const invalid = value.length === 0 || value.includes("|");

        setInvalid(input, invalid);

        return !invalid;
    }

    function validateEmail() {
        const value = email.value.trim();
        const valid = bellEmailPattern.test(value);

        setInvalid(email, !valid);

        emailError.textContent = valid
            ? ""
            : "Please enter a valid Bell email address (name@bell.ca).";

        return valid;
    }

    /* ==========================================
       LIVE INPUT FEEDBACK
       ========================================== */

    [firstName, lastName].forEach((input) => {

        input.addEventListener("blur", () => {
            validateRequiredName(input);
        });

        input.addEventListener("input", () => {
            if (input.classList.contains("invalid")) {
                validateRequiredName(input);
            }
        });

    });

    email.addEventListener("blur", validateEmail);

    email.addEventListener("input", () => {
        if (email.classList.contains("invalid")) {
            validateEmail();
        }
    });

    /* ==========================================
       FORM SUBMISSION
       ========================================== */

    form.addEventListener("submit", (event) => {

        const validFirstName = validateRequiredName(firstName);
        const validLastName = validateRequiredName(lastName);
        const validEmail = validateEmail();

        if (!validFirstName || !validLastName || !validEmail) {

            event.preventDefault();

            if (!validFirstName) {
                firstName.focus();
            } else if (!validLastName) {
                lastName.focus();
            } else {
                email.focus();
            }

            return;
        }

        // Normalize values before submitting
        firstName.value = firstName.value.trim();
        lastName.value = lastName.value.trim();
        email.value = email.value.trim().toLowerCase();

        if (team) {
            team.value = team.value.trim();
        }

        if (reason) {
            reason.value = reason.value.trim();
        }

        // Prevent accidental double submission
        submitButton.disabled = true;
        submitButton.classList.add("loading");

        // Allow normal POST /register request.
        // Spring Boot will handle database persistence.
    });

    /* ==========================================
       RESTORE BUTTON ON BROWSER BACK
       ========================================== */

    window.addEventListener("pageshow", () => {
        submitButton.disabled = false;
        submitButton.classList.remove("loading");
    });

});