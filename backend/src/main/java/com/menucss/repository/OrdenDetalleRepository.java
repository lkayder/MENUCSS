package com.menucss.repository;

import com.menucss.model.OrdenDetalle;
import org.springframework.data.jpa.repository.JpaRepository;

import org.springframework.transaction.annotation.Transactional;
import org.springframework.data.jpa.repository.Query;
import java.util.List;

public interface OrdenDetalleRepository extends JpaRepository<OrdenDetalle, Long> {
    @Transactional
    void deleteByOrden(com.menucss.model.Orden orden);

    @Query(value = "SELECT p.nombre as nombre, SUM(od.cantidad) as cantidad " +
                   "FROM orden_detalles od JOIN platos p ON od.id_menu = p.id_plato " +
                   "GROUP BY p.id_plato " +
                   "ORDER BY cantidad DESC LIMIT 3", nativeQuery = true)
    List<Object[]> findTop3PlatosVendidos();
}
