package com.bodega.sistema.dto;

import java.time.LocalDateTime;

public class ReporteVentaDTO {
    private Long pedidoId;
    private LocalDateTime fecha;
    private String cliente;
    private String tipoPedido;
    private Double total;
    private String estado;
    
    public ReporteVentaDTO(Long pedidoId, LocalDateTime fecha, String cliente, String tipoPedido, Double total, String estado) {
        this.pedidoId = pedidoId;
        this.fecha = fecha;
        this.cliente = cliente;
        this.tipoPedido = tipoPedido;
        this.total = total;
        this.estado = estado;
    }
    
    // Getters y Setters
    public Long getPedidoId() { return pedidoId; }
    public void setPedidoId(Long pedidoId) { this.pedidoId = pedidoId; }
    
    public LocalDateTime getFecha() { return fecha; }
    public void setFecha(LocalDateTime fecha) { this.fecha = fecha; }
    
    public String getCliente() { return cliente; }
    public void setCliente(String cliente) { this.cliente = cliente; }
    
    public String getTipoPedido() { return tipoPedido; }
    public void setTipoPedido(String tipoPedido) { this.tipoPedido = tipoPedido; }
    
    public Double getTotal() { return total; }
    public void setTotal(Double total) { this.total = total; }
    
    public String getEstado() { return estado; }
    public void setEstado(String estado) { this.estado = estado; }
}