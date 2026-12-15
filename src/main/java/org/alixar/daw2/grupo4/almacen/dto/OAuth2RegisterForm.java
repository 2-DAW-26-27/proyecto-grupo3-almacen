package org.alixar.daw2.grupo4.almacen.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class OAuth2RegisterForm {
    @NotBlank(message = "{msg.oauth2.username.notBlank}")
    @Size(min = 3, max = 30, message = "{msg.oauth2.username.size}")
    @Pattern(regexp = "^[a-zA-Z0-9._-]+$", message = "{msg.oauth2.username.pattern}")
    private String username;

    @Email(message = "{msg.oauth2.email.invalid}")
    private String email;
}
