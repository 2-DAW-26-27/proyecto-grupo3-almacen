package org.alixar.daw2.grupo4.almacen.services;

import org.alixar.daw2.grupo4.almacen.entities.User;
import org.alixar.daw2.grupo4.almacen.entities.UserIdentity;
import org.alixar.daw2.grupo4.almacen.oauth2.OAuth2UserInfo;
import org.alixar.daw2.grupo4.almacen.repositories.UserIdentityRepository;
import org.alixar.daw2.grupo4.almacen.repositories.UserRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.annotation.Lazy;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
public class OAuth2AccountService {
    private static final Logger log = LoggerFactory.getLogger(OAuth2AccountService.class);

    private final UserIdentityRepository identityRepository;
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public OAuth2AccountService(UserIdentityRepository identityRepository, UserRepository userRepository, @Lazy PasswordEncoder passwordEncoder) {
        this.identityRepository = identityRepository;
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Transactional
    public Optional<User> resolveUser(OAuth2UserInfo info) {
        Optional<UserIdentity> existing = identityRepository
                .findByProviderAndProviderUserId(info.getProvider(), info.getId());

        if (existing.isPresent()) {
            UserIdentity identity = existing.get();
            identity.setProviderUsername(info.getUsername());
            identity.setEmail(info.getEmail());
            identity.setAvatarUrl(info.getAvatarUrl());
            identity.setLastLoginAt(LocalDateTime.now());
            identityRepository.save(identity);
            return userRepository.findById(identity.getUser().getId());
        }

        if (info.isEmailVerified() && info.getEmail() != null && !info.getEmail().isBlank()) {
            Optional<User> userByEmail = userRepository.findByEmail(info.getEmail());
            if (userByEmail.isPresent()) {
                User user = userByEmail.get();
                log.info("Vinculando automáticamente {} ({}) al usuario {} por email verificado.",
                        info.getProvider(), info.getEmail(), user.getUsername());
                createIdentity(user, info);
                return Optional.of(user);
            }
        }

        return Optional.empty();
    }

    @Transactional
    public void link(Long userId, OAuth2UserInfo info) {
        Optional<UserIdentity> existing = identityRepository
                .findByProviderAndProviderUserId(info.getProvider(), info.getId());

        if (existing.isPresent()) {
            if (!existing.get().getUser().getId().equals(userId)) {
                throw new IllegalStateException("Esta cuenta externa ya está vinculada a otro usuario.");
            }
            return;
        }

        if (identityRepository.existsByUserIdAndProvider(userId, info.getProvider())) {
            throw new IllegalStateException("Ya tienes una cuenta de " + info.getProvider() + " vinculada.");
        }

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("Usuario no encontrado"));
        createIdentity(user, info);
    }

    @Transactional
    public void unlink(Long userId, Long identityId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("Usuario no encontrado"));

        UserIdentity identity = identityRepository.findById(identityId)
                .filter(i -> i.getUser().getId().equals(userId))
                .orElseThrow(() -> new IllegalArgumentException("Identidad no encontrada"));

        long totalIdentities = identityRepository.countByUserId(userId);
        if (!user.hasPassword() && totalIdentities <= 1) {
            throw new IllegalStateException("No puedes desvincular tu único método de acceso sin tener contraseña.");
        }

        identityRepository.delete(identity);
    }

    @Transactional
    public void setLocalPassword(Long userId, String rawPassword, String confirmPassword) {
        if (rawPassword == null || rawPassword.length() < 8) {
            throw new IllegalArgumentException("La contraseña debe tener al menos 8 caracteres.");
        }
        if (!rawPassword.equals(confirmPassword)) {
            throw new IllegalArgumentException("Las contraseñas no coinciden.");
        }

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("Usuario no encontrado."));

        user.setPassword(passwordEncoder.encode(rawPassword));
        userRepository.save(user);
    }

    public List<UserIdentity> getUserIdentities(Long userId) {
        return identityRepository.findByUserIdOrderByProviderAsc(userId);
    }

    private void createIdentity(User user, OAuth2UserInfo info) {
        UserIdentity identity = UserIdentity.builder()
                .user(user)
                .provider(info.getProvider())
                .providerUserId(info.getId())
                .providerUsername(info.getUsername())
                .email(info.getEmail())
                .avatarUrl(info.getAvatarUrl())
                .linkedAt(LocalDateTime.now())
                .lastLoginAt(LocalDateTime.now())
                .build();
        identityRepository.save(identity);
    }
}
