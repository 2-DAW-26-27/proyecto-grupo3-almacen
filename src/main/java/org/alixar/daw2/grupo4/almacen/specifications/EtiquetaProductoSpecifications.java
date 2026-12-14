package org.alixar.daw2.grupo4.almacen.specifications;

import org.alixar.daw2.grupo4.almacen.entities.EtiquetaProducto;
import org.springframework.data.jpa.domain.Specification;

public class EtiquetaProductoSpecifications {


     // Filtra por código de barras (contiene el texto)

    public static Specification<EtiquetaProducto> hasCodigoBarras(String codigoBarras) {
        if (codigoBarras == null || codigoBarras.isBlank()) {
            return (root, query, cb) -> cb.conjunction();
        }
        return (root, query, cb) ->
                cb.like(root.get("codigoBarras"), "%" + codigoBarras + "%");
    }
}
