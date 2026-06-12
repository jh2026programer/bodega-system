package com.bodega.sistema.controller;

import com.bodega.sistema.model.Pedido;
import com.bodega.sistema.service.PedidoService;
import com.bodega.sistema.service.ProductoService;
import com.bodega.sistema.service.ClienteService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

@Controller
public class DashboardController {
    
    @Autowired
    private PedidoService pedidoService;
    
    @Autowired
    private ProductoService productoService;
    
    @Autowired
    private ClienteService clienteService;
    
    @GetMapping("/dashboard")
    public String dashboard(Model model) {
        // Para marcar el sidebar activo
        model.addAttribute("activePage", "dashboard");
        
        // Fecha de hoy
        LocalDateTime inicioHoy = LocalDateTime.now().withHour(0).withMinute(0).withSecond(0).withNano(0);
        LocalDateTime finHoy = LocalDateTime.now();
        
        // Estadísticas básicas
        long pedidosHoy = pedidoService.buscarPorFechas(inicioHoy, finHoy).size();
        long stockBajo = productoService.listarStockBajo().size();
        long totalClientes = clienteService.listarActivos().size();
        
        // Ventas de hoy
        double ventasHoy = pedidoService.buscarPorFechas(inicioHoy, finHoy).stream()
            .filter(p -> p.getEstado().equals("ENTREGADO") || p.getEstado().equals("PAGADO"))
            .mapToDouble(Pedido::getTotal)
            .sum();
        
        // Datos para el gráfico de ventas (últimos 7 días)
        List<String> labels = new ArrayList<>();
        List<Double> ventasData = new ArrayList<>();
        
        for (int i = 6; i >= 0; i--) {
            LocalDate fecha = LocalDate.now().minusDays(i);
            LocalDateTime inicio = fecha.atStartOfDay();
            LocalDateTime fin = fecha.plusDays(1).atStartOfDay();
            
            double totalDia = pedidoService.buscarPorFechas(inicio, fin).stream()
                .filter(p -> p.getEstado().equals("ENTREGADO") || p.getEstado().equals("PAGADO"))
                .mapToDouble(Pedido::getTotal)
                .sum();
            
            labels.add(fecha.format(DateTimeFormatter.ofPattern("dd/MM")));
            ventasData.add(totalDia);
        }
        
        // Datos para el gráfico de tipos de pedido
        List<Pedido> pedidos = pedidoService.listarTodos();
        long localCount = pedidos.stream().filter(p -> p.getTipoPedido().equals("LOCAL")).count();
        long domicilioCount = pedidos.stream().filter(p -> p.getTipoPedido().equals("DOMICILIO")).count();
        
        // Últimos pedidos para la tabla
        List<Pedido> ultimosPedidos = pedidoService.listarTodos();
        if (ultimosPedidos.size() > 5) {
            ultimosPedidos = ultimosPedidos.subList(0, 5);
        }
        
        // Productos con stock bajo
        List<com.bodega.sistema.model.Producto> productosStockBajo = productoService.listarStockBajo();
        if (productosStockBajo.size() > 5) {
            productosStockBajo = productosStockBajo.subList(0, 5);
        }
        
        model.addAttribute("pedidosHoy", pedidosHoy);
        model.addAttribute("stockBajo", stockBajo);
        model.addAttribute("totalClientes", totalClientes);
        model.addAttribute("ventasHoy", ventasHoy);
        model.addAttribute("labels", labels);
        model.addAttribute("ventasData", ventasData);
        model.addAttribute("localCount", localCount);
        model.addAttribute("domicilioCount", domicilioCount);
        model.addAttribute("ultimosPedidos", ultimosPedidos);
        model.addAttribute("productosStockBajo", productosStockBajo);
        
        return "dashboard/inicio";
    }
}