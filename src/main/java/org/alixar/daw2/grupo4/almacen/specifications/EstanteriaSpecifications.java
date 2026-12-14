package org.alixar.daw2.grupo4.almacen.specifications;

import org.alixar.daw2.grupo4.almacen.entities.Estanteria;
import org.springframework.data.jpa.domain.Specification;

public class EstanteriaSpecifications {

     // Filtra por material. Contienes el texto, y no distingue las mayúsculas

    public static Specification<Estanteria> hasMaterial(String material) {
        if (material == null || material.isBlank()) {
            return (root, query, cb) -> cb.conjunction();
        }
        return (root, query, cb) ->
                cb.like(cb.lower(root.get("material")), "%" + material.toLowerCase() + "%");
    }

     // Filtra por el estado de lleno que esté.

    public static Specification<Estanteria> isLleno(Boolean lleno) {
        if (lleno == null) {
            return (root, query, cb) -> cb.conjunction();
        }
        return (root, query, cb) -> cb.equal(root.get("lleno"), lleno);
    }

     // Filtra las estanterías de un pasillo concreto

    public static Specification<Estanteria> hasPasillo(Long pasilloId) {
        if (pasilloId == null) {
            return (root, query, cb) -> cb.conjunction();
        }
        return (root, query, cb) -> cb.equal(root.get("pasillo").get("id"), pasilloId);
    }
}
