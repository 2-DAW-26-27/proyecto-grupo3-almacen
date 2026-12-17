package org.alixar.daw2.grupo4.almacen.oauth2;

import java.util.Map;

public class TwitchUserInfo extends OAuth2UserInfo {
    public TwitchUserInfo(Map<String, Object> attributes) { super(attributes); }

    @Override public String getProvider() { return "twitch"; }
    @Override public String getId() { return String.valueOf(attributes.get("sub")); }
    @Override public String getUsername() {
        Object preferred = attributes.get("preferred_username");
        return preferred != null ? String.valueOf(preferred) : getEmail();
    }
    @Override public String getEmail() { return (String) attributes.get("email"); }
    @Override public boolean isEmailVerified() {
        return Boolean.TRUE.equals(attributes.get("email_verified"));
    }
    @Override public String getName() {
        Object name = attributes.get("name");
        return name != null ? String.valueOf(name) : getUsername();
    }
    @Override public String getAvatarUrl() {
        for (String key : new String[]{"picture", "profile_image_url", "avatar_url"}) {
            Object val = attributes.get(key);
            if (val instanceof String str && !str.isBlank()) {
                return str;
            }
        }
        return null;
    }
}
