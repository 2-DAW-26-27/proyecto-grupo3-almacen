package org.alixar.daw2.grupo4.almacen.controllers;

import jakarta.servlet.http.HttpSession;
import org.alixar.daw2.grupo4.almacen.oauth2.OAuth2ProviderCatalog;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class  LoginController {
    @Autowired
    private OAuth2ProviderCatalog providerCatalog;

    @GetMapping("/login")
    public String login(HttpSession session, Model model) {
        model.addAttribute("providers", providerCatalog.getProviders());
        Object loginError = session.getAttribute("loginError");
        if (loginError != null) {
            model.addAttribute("loginError", loginError);
            session.removeAttribute("loginError");
        }
        return "login"; // Redirige a una plantilla personalizada de login
    }
}

