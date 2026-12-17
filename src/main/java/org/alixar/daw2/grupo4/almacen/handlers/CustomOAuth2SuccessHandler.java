package org.alixar.daw2.grupo4.almacen.handlers;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import org.alixar.daw2.grupo4.almacen.controllers.AccountController;
import org.alixar.daw2.grupo4.almacen.controllers.RegistrationController;
import org.alixar.daw2.grupo4.almacen.entities.User;
import org.alixar.daw2.grupo4.almacen.oauth2.OAuth2UserInfo;
import org.alixar.daw2.grupo4.almacen.oauth2.OAuth2UserInfoFactory;
import org.alixar.daw2.grupo4.almacen.oauth2.PendingOAuth2Registration;
import org.alixar.daw2.grupo4.almacen.repositories.UserRepository;
import org.alixar.daw2.grupo4.almacen.services.OAuth2AccountService;
import org.alixar.daw2.grupo4.almacen.services.SignInService;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.oauth2.client.authentication.OAuth2AuthenticationToken;
import org.springframework.security.web.authentication.AuthenticationSuccessHandler;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.util.Optional;

@Component
public class CustomOAuth2SuccessHandler implements AuthenticationSuccessHandler {
    private final OAuth2AccountService accountService;
    private final SignInService signInService;
    private final UserRepository userRepository;

    public CustomOAuth2SuccessHandler(OAuth2AccountService accountService, SignInService signInService, UserRepository userRepository) {
        this.accountService = accountService;
        this.signInService = signInService;
        this.userRepository = userRepository;
    }

    @Override
    public void onAuthenticationSuccess(HttpServletRequest request, HttpServletResponse response,
                                        Authentication authentication) throws IOException {
        OAuth2AuthenticationToken token = (OAuth2AuthenticationToken) authentication;
        String provider = token.getAuthorizedClientRegistrationId();
        OAuth2UserInfo info = OAuth2UserInfoFactory.from(provider, token.getPrincipal());
        HttpSession session = request.getSession();

        // CASO A: El usuario ya tenía sesión y está vinculando otra cuenta
        Long linkingUserId = (Long) session.getAttribute(AccountController.LINKING_USER_ID);
        String linkingUsername = (String) session.getAttribute(AccountController.LINKING_USERNAME);
        if (linkingUserId != null) {
            session.removeAttribute(AccountController.LINKING_USER_ID);
            session.removeAttribute(AccountController.LINKING_USERNAME);
            try {
                accountService.link(linkingUserId, info);
                session.setAttribute("accountMessage", "Cuenta de " + provider + " vinculada correctamente.");
            } catch (Exception e) {
                session.setAttribute("accountError", e.getMessage());
            }
            UserDetails userDetails = signInService.load(linkingUsername);
            signInService.signIn(userDetails, request, response);
            response.sendRedirect("/accounts");
            return;
        }

        // Buscar cuenta existente o coincidencia por email verificado
        Optional<User> user = accountService.resolveUser(info);

        // CASO C: Cuenta nueva -> completar registro
        if (user.isEmpty()) {
            signInService.signOut(request, response);
            HttpSession newSession = request.getSession(true);
            newSession.setAttribute(RegistrationController.PENDING_REGISTRATION, PendingOAuth2Registration.from(info));
            response.sendRedirect("/register/oauth2");
            return;
        }

        if (!user.get().isEnabled()) {
            signInService.signOut(request, response);
            request.getSession(true).setAttribute("loginError", "Tu cuenta de usuario está deshabilitada.");
            response.sendRedirect("/login");
            return;
        }

        // CASO B: Iniciar sesión como el usuario local con sus roles
        UserDetails userDetails = signInService.load(user.get().getUsername());
        signInService.signIn(userDetails, request, response);

        String providerAvatar = info.getAvatarUrl();
        String avatar = (providerAvatar != null && !providerAvatar.isBlank())
                ? providerAvatar
                : user.get().getImage();

        if (providerAvatar != null && !providerAvatar.isBlank()) {
            user.get().setImage(providerAvatar);
            userRepository.save(user.get());
        }

        if (avatar != null && !avatar.isBlank()) {
            request.getSession(true).setAttribute("userAvatar", avatar);
        } else {
            request.getSession(true).removeAttribute("userAvatar");
        }

        response.sendRedirect("/");
    }
}
