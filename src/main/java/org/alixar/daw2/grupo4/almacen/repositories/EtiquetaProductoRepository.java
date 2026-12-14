package org.alixar.daw2.grupo4.almacen.repositories;

import org.alixar.daw2.grupo4.almacen.entities.EtiquetaProducto;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

 //Repositorio para gestionar las operaciones de acceso a datos de la entidad EtiquetaProducto.

public interface EtiquetaProductoRepository extends JpaRepository<EtiquetaProducto, Long>, JpaSpecificationExecutor<EtiquetaProducto> {

    // Cuando se crea: Existe una etiqueta con el mismo código de barras?
    boolean existsByCodigoBarras(String codigoBarras);

    // Al editar: Existe otra etiqueta distinta a la actual con este codigo?
    boolean existsByCodigoBarrasAndIdNot(String codigoBarras, Long id);

    // Al crear: Esta caja ya tiene una etiqueta asignada?
    boolean existsByCajaId(Long cajaId);

    // Al editar: Esta caja ya tiene otra etiqueta distinta a la actual?
    boolean existsByCajaIdAndIdNot(Long cajaId, Long id);
}