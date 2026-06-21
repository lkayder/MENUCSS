package com.menucss.controller;

import com.menucss.model.Orden;
import com.menucss.model.OrdenDetalle;
import com.menucss.repository.OrdenRepository;
import com.menucss.repository.OrdenDetalleRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/dashboard")
public class DashboardController {

    @Autowired
    private OrdenRepository ordenRepository;

    @Autowired
    private OrdenDetalleRepository ordenDetalleRepository;

    @GetMapping("/metrics")
    public Map<String, Object> getMetrics() {
        long startTime = System.currentTimeMillis();
        
        List<Orden> ordenes = ordenRepository.findAll();
        
        // 1. Ingresos totales (de órdenes que no fueron canceladas/eliminadas)
        BigDecimal ingresosTotales = ordenes.stream()
                .map(Orden::getTotal)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        // 2. Volumen de órdenes exitosas (para simplificar, todas las que existen)
        int ordenesExitosas = ordenes.size();

        // 3. Top 3 platos más vendidos
        Map<String, Object> response = new HashMap<>();
        response.put("ingresosTotales", ingresosTotales);
        response.put("volumenOrdenes", ordenesExitosas);
        response.put("topPlatos", getTopPlatos());
        
        long latency = System.currentTimeMillis() - startTime;
        response.put("latenciaMs", latency);

        return response;
    }

    private List<Map<String, Object>> getTopPlatos() {
        List<Object[]> topData = ordenDetalleRepository.findTop3PlatosVendidos();
        return topData.stream().map(row -> {
            Map<String, Object> map = new HashMap<>();
            map.put("nombre", row[0]);
            map.put("cantidad", row[1]);
            return map;
        }).collect(Collectors.toList());
    }
}
