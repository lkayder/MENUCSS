package com.menucss.controller;

import com.menucss.dto.OrdenDetalleRequest;
import com.menucss.dto.OrdenRequest;
import com.menucss.model.Orden;
import com.menucss.model.OrdenDetalle;
import com.menucss.model.Plato;
import com.menucss.model.Usuario;
import com.menucss.repository.OrdenDetalleRepository;
import com.menucss.repository.OrdenRepository;
import com.menucss.repository.PlatoRepository;
import com.menucss.repository.UsuarioRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@RestController
@RequestMapping("/api/ordenes")
public class OrdenController {

    @Autowired
    private OrdenRepository ordenRepository;

    @Autowired
    private OrdenDetalleRepository ordenDetalleRepository;

    @Autowired
    private PlatoRepository platoRepository;

    @Autowired
    private UsuarioRepository usuarioRepository;

    // Crear una nueva orden (Carrito)
    @PostMapping
    public ResponseEntity<?> crearOrden(@RequestBody OrdenRequest request) {
        Optional<Usuario> usuarioOpt = usuarioRepository.findById(request.getIdUsuario());
        if (!usuarioOpt.isPresent()) {
            return ResponseEntity.badRequest().body("Usuario no encontrado");
        }

        Orden orden = new Orden();
        orden.setUsuario(usuarioOpt.get());
        orden.setCodigoPedido("PED-" + UUID.randomUUID().toString().substring(0, 6).toUpperCase());
        orden.setEstado(Orden.Estado.Recibida);
        
        BigDecimal total = BigDecimal.ZERO;

        // Primero guardamos la orden vacía para tener el ID
        orden.setTotal(total);
        orden = ordenRepository.save(orden);

        // Guardamos los detalles
        for (OrdenDetalleRequest detReq : request.getDetalles()) {
            Optional<Plato> menuOpt = platoRepository.findById(detReq.getIdMenu());
            if (menuOpt.isPresent()) {
                Plato menu = menuOpt.get();
                OrdenDetalle detalle = new OrdenDetalle();
                detalle.setOrden(orden);
                detalle.setMenu(menu);
                detalle.setCantidad(detReq.getCantidad());
                detalle.setVarianteSeleccionada(detReq.getVarianteSeleccionada());
                
                BigDecimal precioUnitario = menu.getPrecio();

                if (detReq.getIdEntrada() != null) {
                    Optional<Plato> entradaOpt = platoRepository.findById(detReq.getIdEntrada());
                    if (entradaOpt.isPresent()) {
                        detalle.setEntrada(entradaOpt.get());
                    }
                } else {
                    // Descuento por no entrada
                    precioUnitario = precioUnitario.subtract(new BigDecimal("2.00"));
                }

                if (detReq.getIdBebida() != null) {
                    Optional<Plato> bebidaOpt = platoRepository.findById(detReq.getIdBebida());
                    if (bebidaOpt.isPresent()) {
                        detalle.setBebida(bebidaOpt.get());
                    }
                } else {
                    // Descuento por no bebida
                    precioUnitario = precioUnitario.subtract(new BigDecimal("1.00"));
                }

                BigDecimal subtotal = precioUnitario.multiply(BigDecimal.valueOf(detReq.getCantidad()));
                detalle.setSubtotal(subtotal);
                
                ordenDetalleRepository.save(detalle);
                orden.getDetalles().add(detalle);
                total = total.add(subtotal);
            }
        }

        // Actualizamos el total de la orden
        orden.setTotal(total);
        ordenRepository.save(orden);

        return ResponseEntity.ok(orden);
    }

    // Obtener todas las órdenes (Panel de Cocina)
    @GetMapping
    public List<Orden> getOrdenes() {
        return ordenRepository.findAll();
    }

    // Cambiar estado de una orden (Cocina)
    @PutMapping("/{id}/estado")
    public ResponseEntity<Orden> cambiarEstado(@PathVariable Long id, @RequestBody String nuevoEstado) {
        Optional<Orden> ordenOpt = ordenRepository.findById(id);
        if (ordenOpt.isPresent()) {
            Orden orden = ordenOpt.get();
            // Remover comillas si viene como string JSON
            String estadoClean = nuevoEstado.replace("\"", "");
            try {
                orden.setEstado(Orden.Estado.valueOf(estadoClean));
                return ResponseEntity.ok(ordenRepository.save(orden));
            } catch (IllegalArgumentException e) {
                return ResponseEntity.badRequest().build();
            }
        }
        return ResponseEntity.notFound().build();
    }

    // Eliminar una orden (Cancelar)
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> cancelarOrden(@PathVariable Long id) {
        Optional<Orden> ordenOpt = ordenRepository.findById(id);
        if (ordenOpt.isPresent()) {
            ordenDetalleRepository.deleteByOrden(ordenOpt.get());
            ordenRepository.deleteById(id);
            return ResponseEntity.noContent().build();
        }
        return ResponseEntity.notFound().build();
    }
}
