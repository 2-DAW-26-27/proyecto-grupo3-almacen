package org.alixar.daw2.grupo4.almacen.oauth2;

import java.util.Map;

public class GenericUserInfo extends OAuth2UserInfo {
    private final String provider;
    private final String fallbackName;

    public GenericUserInfo(String provider, String fallbackName, Map<String, Object> attributes) {
        super(attributes);
        this.provider = provider;
        this.fallbackName = fallbackName;
    }

    @Override public String getProvider() { return provider; }
    @Override public String getId() {
        Object id = attributes.getOrDefault("sub", attributes.get("id"));
        return id != null ? String.valueOf(id) : fallbackName;
    }
    @Override public String getUsername() {
        Object u = attributes.getOrDefault("preferred_username", attributes.getOrDefault("username", attributes.get("login")));
        return u != null ? String.valueOf(u) : fallbackName;
    }
    @Override public String getEmail() { return (String) attributes.get("email"); }
    @Override public boolean isEmailVerified() { return Boolean.TRUE.equals(attributes.get("email_verified")); }
    @Override public String getName() {
        Object n = attributes.get("name");
        return n != null ? String.valueOf(n) : getUsername();
    }
    @Override public String getAvatarUrl() {
        Object pic = attributes.getOrDefault("picture", attributes.get("avatar_url"));
        return pic != null ? String.valueOf(pic) : null;
    }
}
