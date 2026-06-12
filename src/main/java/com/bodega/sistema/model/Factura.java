package com.bodega.sistema.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "facturas")
public class Factura {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(name = "numero_factura", unique = true, nullable = false)
    private String numeroFactura;
    
    @OneToOne
    @JoinColumn(name = "pedido_id")
    private Pedido pedido;
    
    @Column(name = "fecha_emision")
    private LocalDateTime fechaEmision;
    
    private Double total;
    
    private String estado; // "EMITIDA", "ANULADA"
    
    public Factura() {
        this.fechaEmision = LocalDateTime.now();
        this.estado = "EMITIDA";
    }
    
    public Factura(String numeroFactura, Pedido pedido, Double total) {
        this.numeroFactura = numeroFactura;
        this.pedido = pedido;
        this.total = total;
        this.fechaEmision = LocalDateTime.now();
        this.estado = "EMITIDA";
    }
    
    // Getters y Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    
    public String getNumeroFactura() { return numeroFactura; }
    public void setNumeroFactura(String numeroFactura) { this.numeroFactura = numeroFactura; }
    
    public Pedido getPedido() { return pedido; }
    public void setPedido(Pedido pedido) { this.pedido = pedido; }
    
    public LocalDateTime getFechaEmision() { return fechaEmision; }
    public void setFechaEmision(LocalDateTime fechaEmision) { this.fechaEmision = fechaEmision; }
    
    public Double getTotal() { return total; }
    public void setTotal(Double total) { this.total = total; }
    
    public String getEstado() { return estado; }
    public void setEstado(String estado) { this.estado = estado; }
}