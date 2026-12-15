package org.alixar.daw2.grupo4.almacen.oauth2;

import java.io.Serializable;

public record PendingOAuth2Registration(
        String provider,
        String providerUserId,
        String providerUsername,
        String name,
        String email,
        boolean emailVerified,
        String avatarUrl
) implements Serializable {
    public static PendingOAuth2Registration from(OAuth2UserInfo info) {
        return new PendingOAuth2Registration(
                info.getProvider(),
                info.getId(),
                info.getUsername(),
                info.getName(),
                info.getEmail(),
                info.isEmailVerified(),
                info.getAvatarUrl()
        );
    }
}
