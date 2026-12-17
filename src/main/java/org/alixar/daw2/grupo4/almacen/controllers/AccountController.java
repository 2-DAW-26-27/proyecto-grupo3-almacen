package org.alixar.daw2.grupo4.almacen.controllers;

import jakarta.servlet.http.HttpSession;
import org.alixar.daw2.grupo4.almacen.entities.User;
import org.alixar.daw2.grupo4.almacen.entities.UserIdentity;
import org.alixar.daw2.grupo4.almacen.oauth2.OAuth2ProviderCatalog;
import org.alixar.daw2.grupo4.almacen.repositories.UserRepository;
import org.alixar.daw2.grupo4.almacen.services.OAuth2AccountService;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Controller
public class AccountController {
    public static final String LINKING_USER_ID = "LINKING_USER_ID";
    public static final String LINKING_USERNAME = "LINKING_USERNAME";

    private final UserRepository userRepository;
    private final OAuth2AccountService accountService;
    private final OAuth2ProviderCatalog providerCatalog;

    public AccountController(UserRepository userRepository, OAuth2AccountService accountService,
                             OAuth2ProviderCatalog providerCatalog) {
        this.userRepository = userRepository;
        this.accountService = accountService;
        this.providerCatalog = providerCatalog;
    }

    @GetMapping("/accounts")
    public String accounts(Authentication auth, HttpSession session, Model model) {
        User user = userRepository.findByUsername(auth.getName()).orElseThrow();
        List<UserIdentity> identities = accountService.getUserIdentities(user.getId());
        Set<String> linkedProviders = identities.stream().map(UserIdentity::getProvider).collect(Collectors.toSet());

        model.addAttribute("user", user);
        model.addAttribute("identities", identities);
        model.addAttribute("linkedProviders", linkedProviders);
        model.addAttribute("providers", providerCatalog.getProviders());

        model.addAttribute("message", session.getAttribute("accountMessage"));
        model.addAttribute("error", session.getAttribute("accountError"));
        session.removeAttribute("accountMessage");
        session.removeAttribute("accountError");

        return "accounts";
    }

    @GetMapping("/accounts/link/{provider}")
    public String startLinking(@PathVariable String provider, Authentication auth, HttpSession session) {
        User user = userRepository.findByUsername(auth.getName()).orElseThrow();
        session.setAttribute(LINKING_USER_ID, user.getId());
        session.setAttribute(LINKING_USERNAME, user.getUsername());
        return "redirect:/oauth2/authorization/" + provider;
    }

    @PostMapping("/accounts/unlink/{identityId}")
    public String unlink(@PathVariable Long identityId, Authentication auth, HttpSession session) {
        User user = userRepository.findByUsername(auth.getName()).orElseThrow();
        try {
            accountService.unlink(user.getId(), identityId);
            List<UserIdentity> remaining = accountService.getUserIdentities(user.getId());
            if (remaining.isEmpty()) {
                session.removeAttribute("userAvatar");
            } else {
                String nextAvatar = remaining.stream()
                        .map(UserIdentity::getAvatarUrl)
                        .filter(url -> url != null && !url.isBlank())
                        .findFirst()
                        .orElse(null);
                if (nextAvatar != null) {
                    session.setAttribute("userAvatar", nextAvatar);
                } else {
                    session.removeAttribute("userAvatar");
                }
            }
            session.setAttribute("accountMessage", "Cuenta desvinculada correctamente.");
        } catch (Exception e) {
            session.setAttribute("accountError", e.getMessage());
        }
        return "redirect:/accounts";
    }

    @PostMapping("/accounts/password")
    public String setPassword(@RequestParam String password,
                              @RequestParam String confirmPassword,
                              Authentication auth, HttpSession session) {
        User user = userRepository.findByUsername(auth.getName()).orElseThrow();
        try {
            accountService.setLocalPassword(user.getId(), password, confirmPassword);
            session.setAttribute("accountMessage", "Contraseña local establecida. Ya puedes entrar con usuario y contraseña o desvincular proveedores.");
        } catch (Exception e) {
            session.setAttribute("accountError", e.getMessage());
        }
        return "redirect:/accounts";
    }
}
