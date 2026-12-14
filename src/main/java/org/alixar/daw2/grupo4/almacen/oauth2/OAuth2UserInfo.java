package org.alixar.daw2.grupo4.almacen.oauth2;

import lombok.Getter;

import java.util.Map;

@Getter
public abstract class OAuth2UserInfo {
    protected final Map<String, Object> attributes;

    protected OAuth2UserInfo(Map<String, Object> attributes) {
        this.attributes = attributes;
    }

    public abstract String getProvider();
    public abstract String getId();
    public abstract String getUsername();
    public abstract String getEmail();
    public abstract boolean isEmailVerified();
    public abstract String getName();
    public abstract String getAvatarUrl();
}
