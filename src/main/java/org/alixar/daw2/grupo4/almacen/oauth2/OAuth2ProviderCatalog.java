package org.alixar.daw2.grupo4.almacen.oauth2;

import jakarta.annotation.PostConstruct;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.oauth2.client.registration.ClientRegistration;
import org.springframework.security.oauth2.client.registration.ClientRegistrationRepository;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * Catálogo de proveedores OAuth2 configurados en la aplicación.
 * Proporciona métodos para obtener información sobre los proveedores disponibles y sus estilos asociados.
 * También registra los proveedores configurados en el registro de logs al iniciar la aplicación.
 */
@Component
public class OAuth2ProviderCatalog {
    private static final Logger log = LoggerFactory.getLogger(OAuth2ProviderCatalog.class);

    public record ProviderView(String id, String name, String iconClass, String buttonClass) {}

    private static final Map<String, String[]> STYLES = Map.of(
            "facebook", new String[]{"bi-facebook", "btn-primary"},
            "twitch", new String[]{"bi-twitch", "btn-twitch"}
    );

    private final ClientRegistrationRepository registrationRepository;

    public OAuth2ProviderCatalog(ClientRegistrationRepository registrationRepository) {
        this.registrationRepository = registrationRepository;
    }

    /**
     * Obtiene la lista de proveedores OAuth2 configurados.
     *
     * @return Lista de proveedores con su información y estilos asociados.
     */
    public List<ProviderView> getProviders() {
        List<ProviderView> list = new ArrayList<>();
        if (registrationRepository instanceof Iterable<?> iterable) {
            for (ClientRegistration reg : (Iterable<ClientRegistration>) iterable) {
                String id = reg.getRegistrationId();
                String[] style = STYLES.getOrDefault(id, new String[]{"bi-box-arrow-in-right", "btn-secondary"});
                list.add(new ProviderView(id, reg.getClientName(), style[0], style[1]));
            }
        }
        return list;
    }

    /**
     * Registra en el log la lista de proveedores OAuth2 configurados.
     */
    @PostConstruct
    public void logConfiguredProviders() {
        List<String> ids = getProviders().stream().map(ProviderView::id).toList();
        log.info("Proveedores OAuth2 configurados: {}", ids);
    }
}
