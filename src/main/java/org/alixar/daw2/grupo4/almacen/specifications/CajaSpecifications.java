package org.alixar.daw2.grupo4.almacen.specifications;

import org.alixar.daw2.grupo4.almacen.entities.Caja;
import org.springframework.data.jpa.domain.Specification;

public class CajaSpecifications {


     // Filtra las cajas que en su contenido tiene el texto indicado. No distingue mayusculas
    public static Specification<Caja> hasContenido(String contenido) {
        if (contenido == null || contenido.isBlank()) {
            return (root, query, cb) -> cb.conjunction();
        }
        return (root, query, cb) ->
                cb.like(cb.lower(root.get("contenido")), "%" + contenido.toLowerCase() + "%");
    }

     // Filtra las cajas de una estantería concreta

    public static Specification<Caja> hasEstanteria(Long estanteriaId) {
        if (estanteriaId == null) {
            return (root, query, cb) -> cb.conjunction();
        }
        return (root, query, cb) -> cb.equal(root.get("estanteria").get("id"), estanteriaId);
    }
}
