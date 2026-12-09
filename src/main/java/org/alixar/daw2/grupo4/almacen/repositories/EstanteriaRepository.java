package org.alixar.daw2.grupo4.almacen.repositories;

import org.alixar.daw2.grupo4.almacen.entities.Estanteria;
import org.springframework.data.jpa.repository.JpaRepository;

/**
 * Repositorio para gestionar las operaciones de acceso a datos
 * de la entidad Estanteria.
 * Permite realizar operaciones CRUD sobre las estanterías.
 */
public interface EstanteriaRepository extends JpaRepository<Estanteria, Long> {
}