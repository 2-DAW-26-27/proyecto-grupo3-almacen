package org.alixar.daw2.grupo4.almacen.repositories;

import org.alixar.daw2.grupo4.almacen.entities.Pasillo;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface PasilloRepository
        extends JpaRepository<Pasillo, Long>, JpaSpecificationExecutor<Pasillo> {

    @Query("SELECT COUNT(p) > 0 FROM Pasillo p WHERE p.numero = :numero")
    boolean existsPasilloByNumero(@Param("numero") Integer numero);

    @Query("SELECT COUNT(p) > 0 FROM Pasillo p WHERE p.numero = :numero AND p.id != :id")
    boolean existsPasilloByNumeroAndNotId(@Param("numero") Integer numero, @Param("id") Long id);
}