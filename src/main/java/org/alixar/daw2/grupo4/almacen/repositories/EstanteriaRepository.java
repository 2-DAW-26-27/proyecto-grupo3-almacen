package org.alixar.daw2.grupo4.almacen.repositories;

import org.alixar.daw2.grupo4.almacen.entities.Estanteria;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

// Repositorio para gestionar las operaciones de acceso a datos de la entidad Estanteria.

public interface EstanteriaRepository extends JpaRepository<Estanteria, Long>, JpaSpecificationExecutor<Estanteria> {
}
