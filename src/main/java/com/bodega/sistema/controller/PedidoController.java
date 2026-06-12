package com.bodega.sistema.controller;

import com.bodega.sistema.model.Factura;
import com.bodega.sistema.model.Pedido;
import com.bodega.sistema.model.PedidoDetalle;
import com.bodega.sistema.model.Producto;
import com.bodega.sistema.service.*;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Controller
@RequestMapping("/pedidos")
public class PedidoController {
    
    @Autowired
    private PedidoService pedidoService;
    
    @Autowired
    private ClienteService clienteService;
    
    @Autowired
    private ProductoService productoService;
    
    @Autowired
    private RepartidorService repartidorService;
    
    @Autowired
    private UsuarioService usuarioService;
    
    @Autowired
    private FacturaService facturaService;
    
    @GetMapping
    public String listarPedidos(Model model) {
        model.addAttribute("activePage", "pedidos");
        model.addAttribute("pedidos", pedidoService.listarTodos());
        return "pedidos/lista";
    }
    
    @GetMapping("/nuevo")
    public String mostrarFormNuevo(Model model) {
        model.addAttribute("activePage", "pedidos");
        model.addAttribute("pedido", new Pedido());
        
        List<com.bodega.sistema.model.Cliente> clientes = clienteService.listarActivos();
        List<Producto> productos = productoService.listarActivos();
        List<com.bodega.sistema.model.Repartidor> repartidores = repartidorService.listarActivos();
        
        System.out.println("Clientes encontrados: " + clientes.size());
        System.out.println("Productos encontrados: " + productos.size());
        
        model.addAttribute("clientes", clientes);
        model.addAttribute("productos", productos);
        model.addAttribute("repartidores", repartidores);
        
        return "pedidos/formulario";
    }
    
    @PostMapping("/guardar")
    public String guardarPedido(@ModelAttribute Pedido pedido,
                                @RequestParam(value = "clienteId", required = false) Long clienteId,
                                @RequestParam(value = "repartidorId", required = false) Long repartidorId,
                                @RequestParam(value = "productoIds", required = false) List<Long> productoIds,
                                @RequestParam(value = "cantidades", required = false) List<Integer> cantidades,
                                Authentication auth,
                                RedirectAttributes redirectAttributes) {
        try {
            // Validar que haya productos
            if (productoIds == null || productoIds.isEmpty()) {
                redirectAttributes.addFlashAttribute("errorMsg", "Debe agregar al menos un producto");
                return "redirect:/pedidos/nuevo";
            }
            
            // Validar cliente
            if (clienteId == null || clienteId <= 0) {
                redirectAttributes.addFlashAttribute("errorMsg", "Debe seleccionar un cliente");
                return "redirect:/pedidos/nuevo";
            }
            
            // Asignar cliente
            pedido.setCliente(clienteService.buscarPorId(clienteId).orElse(null));
            
            // Asignar repartidor (solo para domicilio)
            if ("DOMICILIO".equals(pedido.getTipoPedido()) && repartidorId != null && repartidorId > 0) {
                pedido.setRepartidor(repartidorService.buscarPorId(repartidorId).orElse(null));
            }
            
            // Asignar usuario que atiende
            String email = auth.getName();
            pedido.setUsuario(usuarioService.buscarPorEmail(email).orElse(null));
            
            // Procesar productos y calcular totales
            List<PedidoDetalle> detalles = new ArrayList<>();
            double subtotal = 0.0;
            
            for (int i = 0; i < productoIds.size(); i++) {
                Long productoId = productoIds.get(i);
                int cantidad = cantidades.get(i);
                
                Producto producto = productoService.buscarPorId(productoId).orElse(null);
                if (producto == null) {
                    redirectAttributes.addFlashAttribute("errorMsg", "Producto no encontrado");
                    return "redirect:/pedidos/nuevo";
                }
                
                // VALIDAR STOCK
                if (cantidad > producto.getStock()) {
                    redirectAttributes.addFlashAttribute("errorMsg", 
                        "Stock insuficiente para '" + producto.getNombre() + "'. Disponible: " + producto.getStock());
                    return "redirect:/pedidos/nuevo";
                }
                
                if (cantidad <= 0) {
                    redirectAttributes.addFlashAttribute("errorMsg", "La cantidad debe ser mayor a 0");
                    return "redirect:/pedidos/nuevo";
                }
                
                // Calcular subtotal del producto
                double precioVenta = producto.getPrecioVenta() != null ? producto.getPrecioVenta() : 0;
                double totalProducto = precioVenta * cantidad;
                subtotal += totalProducto;
                
                PedidoDetalle detalle = new PedidoDetalle(producto, cantidad);
                detalle.setPedido(pedido);
                detalle.setPrecioUnitario(precioVenta);
                detalle.setSubtotal(totalProducto);
                detalles.add(detalle);
            }
            
            // Calcular IVA (19%) y total
            double iva = subtotal * 0.19;
            double costoEnvio = pedido.getCostoEnvio() != null ? pedido.getCostoEnvio() : 0;
            double total = subtotal + iva + costoEnvio;
            
            // Asignar valores al pedido
            pedido.setDetalles(detalles);
            pedido.setSubtotal(subtotal);
            pedido.setTotal(total);
            
            // Guardar pedido
            pedidoService.guardar(pedido);
            
            // DESCONTAR STOCK después de guardar
            for (PedidoDetalle detalle : detalles) {
                Producto producto = detalle.getProducto();
                producto.setStock(producto.getStock() - detalle.getCantidad());
                productoService.guardar(producto);
            }
            
            redirectAttributes.addFlashAttribute("successMsg", 
                "Pedido #" + pedido.getId() + " guardado correctamente. Total: $" + String.format("%,.0f", total));
            
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMsg", "Error al guardar: " + e.getMessage());
            e.printStackTrace();
        }
        return "redirect:/pedidos";
    }
    
    @GetMapping("/cambiar-estado/{id}/{estado}")
    public String cambiarEstado(@PathVariable Long id, @PathVariable String estado, RedirectAttributes redirectAttributes) {
        try {
            pedidoService.actualizarEstado(id, estado);
            redirectAttributes.addFlashAttribute("successMsg", "Estado actualizado correctamente");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMsg", "Error al actualizar estado: " + e.getMessage());
        }
        return "redirect:/pedidos";
    }
    
    @GetMapping("/ver/{id}")
    public String verPedido(@PathVariable Long id, Model model) {
        Pedido pedido = pedidoService.buscarPorId(id)
            .orElseThrow(() -> new RuntimeException("Pedido no encontrado"));
        model.addAttribute("pedido", pedido);
        return "pedidos/ver";
    }
    
    @GetMapping("/facturar/{id}")
    public void facturarPedido(@PathVariable Long id, HttpServletResponse response) throws Exception {
        Pedido pedido = pedidoService.buscarPorId(id)
            .orElseThrow(() -> new RuntimeException("Pedido no encontrado"));
        
        // Verificar si ya tiene factura
        Optional<Factura> facturaExistente = facturaService.buscarPorPedidoId(id);
        Factura factura;
        
        if (facturaExistente.isPresent()) {
            factura = facturaExistente.get();
        } else {
            factura = facturaService.generarFactura(pedido);
        }
        
        facturaService.generarPDF(factura, response);
    }
}