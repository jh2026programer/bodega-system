package com.bodega.sistema.dto;

public class ProductoVendidoDTO {
    private String productoNombre;
    private Long cantidadVendida;
    private Double totalVendido;
    
    public ProductoVendidoDTO(String productoNombre, Long cantidadVendida, Double totalVendido) {
        this.productoNombre = productoNombre;
        this.cantidadVendida = cantidadVendida;
        this.totalVendido = totalVendido;
    }
    
    // Getters y Setters
    public String getProductoNombre() { return productoNombre; }
    public void setProductoNombre(String productoNombre) { this.productoNombre = productoNombre; }
    
    public Long getCantidadVendida() { return cantidadVendida; }
    public void setCantidadVendida(Long cantidadVendida) { this.cantidadVendida = cantidadVendida; }
    
    public Double getTotalVendido() { return totalVendido; }
    public void setTotalVendido(Double totalVendido) { this.totalVendido = totalVendido; }
}