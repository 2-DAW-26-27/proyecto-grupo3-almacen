package org.alixar.daw2.grupo4.almacen.oauth2;

import java.util.Map;

public class FacebookUserInfo extends OAuth2UserInfo {
    public FacebookUserInfo(Map<String, Object> attributes) { super(attributes); }

    @Override public String getProvider() { return "facebook"; }
    @Override public String getId() { return String.valueOf(attributes.get("id")); }
    @Override public String getUsername() {
        String name = getName();
        return (name != null && !name.isBlank()) ? name : getEmail();
    }
    @Override public String getEmail() { return (String) attributes.get("email"); }
    @Override public boolean isEmailVerified() { return false; }
    @Override public String getName() { return (String) attributes.get("name"); }

    @Override
    public String getAvatarUrl() {
        Object pictureObj = attributes.get("picture");
        if (pictureObj instanceof Map<?, ?> pictureMap) {
            Object dataObj = pictureMap.get("data");
            if (dataObj instanceof Map<?, ?> dataMap) {
                Object url = dataMap.get("url");
                if (url instanceof String urlStr && !urlStr.isBlank()) {
                    return urlStr;
                }
            }
        }
        return null;
    }
}
