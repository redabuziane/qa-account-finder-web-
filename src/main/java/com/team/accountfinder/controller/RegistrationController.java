package com.team.accountfinder.controller;

import com.team.accountfinder.model.RegistrationRequest;
import com.team.accountfinder.repository.AppUserRepository;
import com.team.accountfinder.repository.RegistrationRequestRepository;

import java.util.Locale;
import java.util.regex.Pattern;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class RegistrationController {

    private static final Pattern BELL_EMAIL =
            Pattern.compile(
                    "^[A-Za-z0-9._%+-]+@bell\\.ca$",
                    Pattern.CASE_INSENSITIVE
            );

    private final RegistrationRequestRepository requestRepository;
    private final AppUserRepository userRepository;

    public RegistrationController(
            RegistrationRequestRepository requestRepository,
            AppUserRepository userRepository) {

        this.requestRepository = requestRepository;
        this.userRepository = userRepository;
    }

    /* ==========================================
       DISPLAY REGISTRATION PAGE
       ========================================== */

    @GetMapping("/register")
    public String showRegistrationPage() {

        return "registration";
    }

    /* ==========================================
       SUBMIT REGISTRATION REQUEST
       ========================================== */

    @PostMapping("/register")
    public String submitRegistration(
            @RequestParam String firstName,
            @RequestParam String lastName,
            @RequestParam String email,
            @RequestParam(required = false) String team,
            @RequestParam(required = false) String reason,
            Model model,
            RedirectAttributes redirectAttributes) {

        // Normalize submitted values

        firstName = firstName.trim();
        lastName = lastName.trim();
        email = email.trim().toLowerCase(Locale.ROOT);

        team = team == null ? "" : team.trim();
        reason = reason == null ? "" : reason.trim();

        /* =====================================
           VALIDATE FIRST AND LAST NAME
           ===================================== */

        if (firstName.isBlank()
                || lastName.isBlank()
                || firstName.length() > 100
                || lastName.length() > 100
                || firstName.contains("|")
                || lastName.contains("|")) {

            model.addAttribute(
                    "errorMessage",
                    "Please enter a valid first and last name."
            );

            return "registration";
        }

        /* =====================================
           VALIDATE BELL EMAIL
           ===================================== */

        if (email.length() > 255
                || !BELL_EMAIL.matcher(email).matches()) {

            model.addAttribute(
                    "errorMessage",
                    "Please enter a valid Bell email address."
            );

            return "registration";
        }

        /* =====================================
           VALIDATE OPTIONAL FIELDS
           ===================================== */

        if (team.length() > 150 || reason.length() > 500) {

            model.addAttribute(
                    "errorMessage",
                    "Team or reason exceeds the allowed length."
            );

            return "registration";
        }

        /* =====================================
           CHECK EXISTING USER
           ===================================== */

        if (userRepository.findByEmail(email).isPresent()) {

            model.addAttribute(
                    "errorMessage",
                    "This email already has an account."
            );

            return "registration";
        }

        /* =====================================
           CHECK EXISTING PENDING REQUEST
           ===================================== */

        if (requestRepository.existsPendingByEmail(email)) {

            model.addAttribute(
                    "errorMessage",
                    "An access request is already pending for this email."
            );

            return "registration";
        }

        /* =====================================
           CREATE REGISTRATION REQUEST
           ===================================== */

        RegistrationRequest request = new RegistrationRequest();

        request.setFirstName(firstName);
        request.setLastName(lastName);
        request.setEmail(email);
        request.setTeam(team);
        request.setReason(reason);
        request.setStatus("PENDING");

        try {

            requestRepository.createRequest(request);

        } catch (DataIntegrityViolationException exception) {

            model.addAttribute(
                    "errorMessage",
                    "This request could not be submitted. " +
                    "A pending request may already exist."
            );

            return "registration";
        }

        /* =====================================
           SUCCESS MESSAGE
           ===================================== */

        redirectAttributes.addFlashAttribute(
                "successMessage",
                "Your access request has been submitted successfully. " +
                "An administrator will review it."
        );

        return "redirect:/register";
    }
}