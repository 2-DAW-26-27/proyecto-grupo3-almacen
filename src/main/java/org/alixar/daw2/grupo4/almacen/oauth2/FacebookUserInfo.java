package org.alixar.daw2.grupo4.almacen.oauth2;

import java.util.Map;

public class FacebookUserInfo extends OAuth2UserInfo {
    public FacebookUserInfo(Map<String, Object> attributes) { super(attributes); }

    @Override public String getProvider() { return "facebook"; }
    @Override public String getId() { return String.valueOf(attributes.get("id")); }
    @Override public String getUsername() {
        String email = getEmail();
        return email != null ? email : getName();
    }
    @Override public String getEmail() { return (String) attributes.get("email"); }
    @Override public boolean isEmailVerified() { return false; }
    @Override public String getName() { return (String) attributes.get("name"); }

    @Override
    public String getAvatarUrl() {
        if (attributes.get("picture") instanceof Map<?, ?> pictureObj) {
            if (pictureObj.get("data") instanceof Map<?, ?> dataObj) {
                Object url = dataObj.get("url");
                if (url != null) return String.valueOf(url);
            }
        }
        return "https://graph.facebook.com/" + getId() + "/picture?type=large";
    }
}
