package org.alixar.daw2.grupo4.almacen.repositories;

import org.alixar.daw2.grupo4.almacen.entities.Caja;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

// Repositorio para gestionar las operaciones de acceso a datos de la entidad Caja.

public interface CajaRepository extends JpaRepository<Caja, Long>, JpaSpecificationExecutor<Caja> {
}
