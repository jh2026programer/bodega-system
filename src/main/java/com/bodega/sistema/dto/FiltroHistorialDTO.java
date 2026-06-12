package com.bodega.sistema.dto;

import java.time.LocalDateTime;

public class FiltroHistorialDTO {
    private LocalDateTime fechaInicio;
    private LocalDateTime fechaFin;
    private String tipoPedido;
    private String estado;
    
    // Getters y Setters
    public LocalDateTime getFechaInicio() { return fechaInicio; }
    public void setFechaInicio(LocalDateTime fechaInicio) { this.fechaInicio = fechaInicio; }
    
    public LocalDateTime getFechaFin() { return fechaFin; }
    public void setFechaFin(LocalDateTime fechaFin) { this.fechaFin = fechaFin; }
    
    public String getTipoPedido() { return tipoPedido; }
    public void setTipoPedido(String tipoPedido) { this.tipoPedido = tipoPedido; }
    
    public String getEstado() { return estado; }
    public void setEstado(String estado) { this.estado = estado; }
}