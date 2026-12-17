package org.alixar.daw2.grupo4.almacen.controllers;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import org.alixar.daw2.grupo4.almacen.dto.OAuth2RegisterForm;
import org.alixar.daw2.grupo4.almacen.entities.User;
import org.alixar.daw2.grupo4.almacen.oauth2.PendingOAuth2Registration;
import org.alixar.daw2.grupo4.almacen.services.SignInService;
import org.alixar.daw2.grupo4.almacen.services.UserRegistrationService;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;

@Controller
public class RegistrationController {
    public static final String PENDING_REGISTRATION = "PENDING_OAUTH2_REGISTRATION";

    private final UserRegistrationService registrationService;
    private final SignInService signInService;

    public RegistrationController(UserRegistrationService registrationService, SignInService signInService) {
        this.registrationService = registrationService;
        this.signInService = signInService;
    }

    @GetMapping("/register/oauth2")
    public String showOAuth2Register(HttpSession session, Model model) {
        PendingOAuth2Registration pending = (PendingOAuth2Registration) session.getAttribute(PENDING_REGISTRATION);
        if (pending == null) {
            return "redirect:/login";
        }

        OAuth2RegisterForm form = new OAuth2RegisterForm();
        form.setUsername(registrationService.suggestUsername(pending));
        form.setEmail(pending.email());

        model.addAttribute("pending", pending);
        model.addAttribute("form", form);
        return "register-oauth2";
    }

    @PostMapping("/register/oauth2")
    public String processOAuth2Register(@Valid @ModelAttribute("form") OAuth2RegisterForm form,
                                        BindingResult result, HttpSession session, Model model,
                                        HttpServletRequest request, HttpServletResponse response) {
        PendingOAuth2Registration pending = (PendingOAuth2Registration) session.getAttribute(PENDING_REGISTRATION);
        if (pending == null) {
            return "redirect:/login";
        }

        if (result.hasErrors()) {
            model.addAttribute("pending", pending);
            return "register-oauth2";
        }

        try {
            User user = registrationService.registerOAuth2User(form.getUsername(), form.getEmail(), pending);
            session.removeAttribute(PENDING_REGISTRATION);
            UserDetails userDetails = signInService.load(user.getUsername());
            signInService.signIn(userDetails, request, response);
            if (user.getImage() != null && !user.getImage().isBlank()) {
                request.getSession(true).setAttribute("userAvatar", user.getImage());
            }
            return "redirect:/";
        } catch (IllegalArgumentException e) {
            model.addAttribute("pending", pending);
            model.addAttribute("error", e.getMessage());
            return "register-oauth2";
        }
    }
}
