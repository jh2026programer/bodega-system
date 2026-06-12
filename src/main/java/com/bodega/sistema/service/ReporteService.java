package com.bodega.sistema.service;

import com.bodega.sistema.dto.ProductoVendidoDTO;
import com.bodega.sistema.dto.ReporteVentaDTO;
import com.bodega.sistema.model.Pedido;
import com.bodega.sistema.model.PedidoDetalle;
import com.bodega.sistema.repository.PedidoRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class ReporteService {
    
    @Autowired
    private PedidoRepository pedidoRepository;
    
    public List<ReporteVentaDTO> obtenerVentasPorPeriodo(LocalDateTime inicio, LocalDateTime fin) {
        List<Pedido> pedidos = pedidoRepository.findByFechaPedidoBetween(inicio, fin);
        
        return pedidos.stream()
            .filter(p -> p.getEstado().equals("ENTREGADO") || p.getEstado().equals("PAGADO"))
            .map(p -> new ReporteVentaDTO(
                p.getId(),
                p.getFechaPedido(),
                p.getCliente() != null ? p.getCliente().getNombre() : "N/A",
                p.getTipoPedido(),
                p.getTotal(),
                p.getEstado()
            ))
            .collect(Collectors.toList());
    }
    
    public List<ProductoVendidoDTO> obtenerProductosMasVendidos(LocalDateTime inicio, LocalDateTime fin) {
        List<Pedido> pedidos = pedidoRepository.findByFechaPedidoBetween(inicio, fin);
        
        Map<String, Long> cantidadPorProducto = new HashMap<>();
        Map<String, Double> totalPorProducto = new HashMap<>();
        
        for (Pedido pedido : pedidos) {
            for (PedidoDetalle detalle : pedido.getDetalles()) {
                String nombreProducto = detalle.getProducto().getNombre();
                cantidadPorProducto.merge(nombreProducto, (long) detalle.getCantidad(), Long::sum);
                totalPorProducto.merge(nombreProducto, detalle.getSubtotal(), Double::sum);
            }
        }
        
        List<ProductoVendidoDTO> resultado = new ArrayList<>();
        for (String nombre : cantidadPorProducto.keySet()) {
            resultado.add(new ProductoVendidoDTO(nombre, cantidadPorProducto.get(nombre), totalPorProducto.get(nombre)));
        }
        
        // Ordenar por cantidad vendida (mayor a menor)
        resultado.sort((a, b) -> b.getCantidadVendida().compareTo(a.getCantidadVendida()));
        
        return resultado;
    }
    
    public Double obtenerTotalVentasPeriodo(LocalDateTime inicio, LocalDateTime fin) {
        List<Pedido> pedidos = pedidoRepository.findByFechaPedidoBetween(inicio, fin);
        return pedidos.stream()
            .filter(p -> p.getEstado().equals("ENTREGADO") || p.getEstado().equals("PAGADO"))
            .mapToDouble(Pedido::getTotal)
            .sum();
    }
    
    public Long obtenerCantidadPedidosPeriodo(LocalDateTime inicio, LocalDateTime fin) {
        List<Pedido> pedidos = pedidoRepository.findByFechaPedidoBetween(inicio, fin);
        return (long) pedidos.size();
    }
}