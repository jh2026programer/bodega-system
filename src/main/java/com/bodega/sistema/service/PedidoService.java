package com.bodega.sistema.service;

import com.bodega.sistema.model.Pedido;
import com.bodega.sistema.model.PedidoDetalle;
import com.bodega.sistema.model.Producto;
import com.bodega.sistema.repository.PedidoRepository;
import com.bodega.sistema.repository.PedidoDetalleRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
public class PedidoService {
    
    @Autowired
    private PedidoRepository pedidoRepository;
    
    @Autowired
    private PedidoDetalleRepository pedidoDetalleRepository;
    
    @Autowired
    private ProductoService productoService;
    
    public List<Pedido> listarTodos() {
        return pedidoRepository.findAll();
    }
    
    public Optional<Pedido> buscarPorId(Long id) {
        return pedidoRepository.findById(id);
    }
    
    public List<Pedido> buscarPorEstado(String estado) {
        return pedidoRepository.findByEstado(estado);
    }
    
    // ✅ CORREGIDO: Faltaba la 'L' en LocalDateTime
    public List<Pedido> buscarPorFechas(LocalDateTime inicio, LocalDateTime fin) {
        return pedidoRepository.findByFechaPedidoBetween(inicio, fin);
    }
    
    @Transactional
    public Pedido guardar(Pedido pedido) {
        // Calcular subtotal y total
        double subtotal = 0.0;
        for (PedidoDetalle detalle : pedido.getDetalles()) {
            detalle.setPedido(pedido);
            subtotal += detalle.getSubtotal();
            
            // Descontar stock
            Producto producto = detalle.getProducto();
            producto.setStock(producto.getStock() - detalle.getCantidad());
            productoService.guardar(producto);
        }
        pedido.setSubtotal(subtotal);
        pedido.setTotal(subtotal + pedido.getCostoEnvio());
        
        return pedidoRepository.save(pedido);
    }
    
    @Transactional
    public Pedido actualizarEstado(Long id, String nuevoEstado) {
        Pedido pedido = pedidoRepository.findById(id)
            .orElseThrow(() -> new RuntimeException("Pedido no encontrado"));
        pedido.setEstado(nuevoEstado);
        
        if (nuevoEstado.equals("ENTREGADO")) {
            pedido.setFechaEntrega(LocalDateTime.now());
        }
        
        return pedidoRepository.save(pedido);
    }
}