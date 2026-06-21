package com.menucss.model;

import jakarta.persistence.*;
import java.math.BigDecimal;

@Entity
@Table(name = "orden_detalles")
public class OrdenDetalle {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long idDetalle;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_orden", nullable = false)
    @com.fasterxml.jackson.annotation.JsonBackReference
    private Orden orden;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_menu", nullable = false)
    private Plato menu;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_entrada")
    private Plato entrada;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_bebida")
    private Plato bebida;

    @Column(nullable = false)
    private Integer cantidad;

    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal subtotal;

    @Column(name = "variante_seleccionada", length = 50)
    private String varianteSeleccionada;

    // Getters and Setters
    public Long getIdDetalle() {
        return idDetalle;
    }

    public void setIdDetalle(Long idDetalle) {
        this.idDetalle = idDetalle;
    }

    public Orden getOrden() {
        return orden;
    }

    public void setOrden(Orden orden) {
        this.orden = orden;
    }

    public Plato getMenu() {
        return menu;
    }

    public void setMenu(Plato menu) {
        this.menu = menu;
    }

    public Plato getEntrada() {
        return entrada;
    }

    public void setEntrada(Plato entrada) {
        this.entrada = entrada;
    }

    public Plato getBebida() {
        return bebida;
    }

    public void setBebida(Plato bebida) {
        this.bebida = bebida;
    }

    public Integer getCantidad() {
        return cantidad;
    }

    public void setCantidad(Integer cantidad) {
        this.cantidad = cantidad;
    }

    public BigDecimal getSubtotal() {
        return subtotal;
    }

    public void setSubtotal(BigDecimal subtotal) {
        this.subtotal = subtotal;
    }

    public String getVarianteSeleccionada() {
        return varianteSeleccionada;
    }

    public void setVarianteSeleccionada(String varianteSeleccionada) {
        this.varianteSeleccionada = varianteSeleccionada;
    }
}
