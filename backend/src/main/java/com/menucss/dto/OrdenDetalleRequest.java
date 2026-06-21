package com.menucss.dto;

public class OrdenDetalleRequest {
    private Long idMenu;
    private Long idEntrada;
    private Long idBebida;
    private Integer cantidad;
    private String varianteSeleccionada;

    public Long getIdMenu() {
        return idMenu;
    }

    public void setIdMenu(Long idMenu) {
        this.idMenu = idMenu;
    }

    public Long getIdEntrada() {
        return idEntrada;
    }

    public void setIdEntrada(Long idEntrada) {
        this.idEntrada = idEntrada;
    }

    public Long getIdBebida() {
        return idBebida;
    }

    public void setIdBebida(Long idBebida) {
        this.idBebida = idBebida;
    }

    public Integer getCantidad() {
        return cantidad;
    }

    public void setCantidad(Integer cantidad) {
        this.cantidad = cantidad;
    }

    public String getVarianteSeleccionada() {
        return varianteSeleccionada;
    }

    public void setVarianteSeleccionada(String varianteSeleccionada) {
        this.varianteSeleccionada = varianteSeleccionada;
    }
}
