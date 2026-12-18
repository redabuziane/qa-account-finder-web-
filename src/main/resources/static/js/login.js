/* =====================================
   QA ACCOUNT CENTER - LOGIN
===================================== */

document.addEventListener("DOMContentLoaded", () => {

    const loginForm = document.getElementById("loginForm");
    const emailInput = document.getElementById("username");
    const passwordInput = document.getElementById("password");

    const togglePassword = document.getElementById("togglePassword");
    const loginButton = document.getElementById("loginButton");

    const emailError = document.getElementById("emailError");

    if (
        !loginForm ||
        !emailInput ||
        !passwordInput ||
        !togglePassword ||
        !loginButton ||
        !emailError
    ) {
        return;
    }

    /* =====================================
       SHOW / HIDE PASSWORD
    ===================================== */

    togglePassword.addEventListener("click", () => {

        const isHidden = passwordInput.type === "password";

        passwordInput.type = isHidden ? "text" : "password";

        togglePassword.textContent = isHidden ? "Hide" : "Show";

        togglePassword.setAttribute(
            "aria-label",
            isHidden ? "Hide password" : "Show password"
        );

        togglePassword.setAttribute(
            "aria-pressed",
            String(isHidden)
        );

    });


    /* =====================================
       BELL EMAIL VALIDATION
    ===================================== */

    function validateEmail() {

        const email = emailInput.value.trim();

        const bellEmailPattern =
            /^[^\s@]+@bell\.ca$/i;

        if (!bellEmailPattern.test(email)) {

            emailError.textContent =
                "Please enter a valid Bell email address.";

            emailInput.classList.add("invalid");

            return false;
        }

        emailError.textContent = "";
        emailInput.classList.remove("invalid");

        return true;
    }

    emailInput.addEventListener("blur", validateEmail);

    emailInput.addEventListener("input", () => {

        if (emailInput.classList.contains("invalid")) {
            validateEmail();
        }

    });


    /* =====================================
       LOGIN SUBMISSION
    ===================================== */

    loginForm.addEventListener("submit", (event) => {

        if (!validateEmail()) {

            event.preventDefault();
            emailInput.focus();

            return;
        }

        if (!passwordInput.value) {

            event.preventDefault();
            passwordInput.focus();

            return;
        }

        // Normalize the email before sending it.
        emailInput.value =
            emailInput.value.trim().toLowerCase();

        // Show loading state.
        loginButton.classList.add("loading");
        loginButton.disabled = true;

        // Allow the normal Spring Security POST /login request.
    });

    // Restore the button if the browser restores this page
    // from its back-forward cache.
    window.addEventListener("pageshow", () => {

        loginButton.classList.remove("loading");
        loginButton.disabled = false;

    });

});