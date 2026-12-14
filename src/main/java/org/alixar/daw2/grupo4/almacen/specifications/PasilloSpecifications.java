package org.alixar.daw2.grupo4.almacen.specifications;

import org.alixar.daw2.grupo4.almacen.entities.Pasillo;
import org.springframework.data.jpa.domain.Specification;

public class PasilloSpecifications {

    // Filtra por el numero de pasillo exacto

    public static Specification<Pasillo> hasNumero(Integer numero) {
        if (numero == null) {
            return (root, query, cb) -> cb.conjunction();
        }
        return (root, query, cb) -> cb.equal(root.get("numero"), numero);
    }

     // Filtra los pasillos de un almacén concreto.

    public static Specification<Pasillo> hasAlmacen(Long almacenId) {
        if (almacenId == null) {
            return (root, query, cb) -> cb.conjunction();
        }
        return (root, query, cb) -> cb.equal(root.get("almacen").get("id"), almacenId);
    }
}
