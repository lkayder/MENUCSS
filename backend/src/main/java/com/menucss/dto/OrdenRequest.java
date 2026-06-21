package com.menucss.dto;

import java.util.List;

public class OrdenRequest {
    private Long idUsuario;
    private List<OrdenDetalleRequest> detalles;

    public Long getIdUsuario() {
        return idUsuario;
    }

    public void setIdUsuario(Long idUsuario) {
        this.idUsuario = idUsuario;
    }

    public List<OrdenDetalleRequest> getDetalles() {
        return detalles;
    }

    public void setDetalles(List<OrdenDetalleRequest> detalles) {
        this.detalles = detalles;
    }
}
