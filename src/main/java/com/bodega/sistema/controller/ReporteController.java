package com.bodega.sistema.controller;

import com.bodega.sistema.dto.ProductoVendidoDTO;
import com.bodega.sistema.dto.ReporteVentaDTO;
import com.bodega.sistema.service.PedidoService;
import com.bodega.sistema.service.ProductoService;
import com.bodega.sistema.service.ReporteService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import java.time.LocalDate;
import java.time.LocalDateTime;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDateTime;
import java.util.List;

@Controller
@RequestMapping("/reportes")
public class ReporteController {
    
    @Autowired
    private ReporteService reporteService;
    
    @Autowired
    private PedidoService pedidoService;
    
    @Autowired
    private ProductoService productoService;
    
    @GetMapping
    public String menuReportes(Model model) {
        model.addAttribute("activePage", "reportes");
        return "reportes/menu";
    }
    
    @GetMapping("/ventas")
    public String reporteVentas(@RequestParam(required = false) @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate fechaInicio,
                                @RequestParam(required = false) @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate fechaFin,
                                Model model) {
        model.addAttribute("activePage", "reportes");
        model.addAttribute("pageTitle", "Ventas por Período");
        model.addAttribute("pageSubtitle", "Análisis detallado de ventas");
        
        if (fechaInicio == null) {
            fechaInicio = LocalDate.now().minusDays(30);
        }
        if (fechaFin == null) {
            fechaFin = LocalDate.now();
        }
        
        LocalDateTime inicio = fechaInicio.atStartOfDay();
        LocalDateTime fin = fechaFin.atTime(23, 59, 59);
        
        List<ReporteVentaDTO> ventas = reporteService.obtenerVentasPorPeriodo(inicio, fin);
        double totalVentas = reporteService.obtenerTotalVentasPeriodo(inicio, fin);
        long totalPedidos = reporteService.obtenerCantidadPedidosPeriodo(inicio, fin);
        double ticketPromedio = totalPedidos > 0 ? totalVentas / totalPedidos : 0;
        
        model.addAttribute("fechaInicio", fechaInicio);
        model.addAttribute("fechaFin", fechaFin);
        model.addAttribute("ventas", ventas);
        model.addAttribute("totalVentas", totalVentas);
        model.addAttribute("totalPedidos", totalPedidos);
        model.addAttribute("ticketPromedio", ticketPromedio);
        
        return "reportes/ventas";
    }

    @GetMapping("/productos-mas-vendidos")
    public String reporteProductosMasVendidos(@RequestParam(required = false) @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate fechaInicio,
                                              @RequestParam(required = false) @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate fechaFin,
                                              Model model) {
        model.addAttribute("activePage", "reportes");
        
        if (fechaInicio == null) {
            fechaInicio = LocalDate.now().minusDays(30);
        }
        if (fechaFin == null) {
            fechaFin = LocalDate.now();
        }
        
        LocalDateTime inicio = fechaInicio.atStartOfDay();
        LocalDateTime fin = fechaFin.atTime(23, 59, 59);
        
        List<ProductoVendidoDTO> productos = reporteService.obtenerProductosMasVendidos(inicio, fin);
        
        model.addAttribute("fechaInicio", fechaInicio);
        model.addAttribute("fechaFin", fechaFin);
        model.addAttribute("productos", productos);
        
        return "reportes/productos-mas-vendidos";
    }

    @GetMapping("/historial")
    public String historialPedidos(@RequestParam(required = false) @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate fechaInicio,
                                   @RequestParam(required = false) @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate fechaFin,
                                   @RequestParam(required = false) String estado,
                                   Model model) {
        model.addAttribute("activePage", "reportes");
        
        if (fechaInicio == null) {
            fechaInicio = LocalDate.now().minusDays(30);
        }
        if (fechaFin == null) {
            fechaFin = LocalDate.now();
        }
        
        LocalDateTime inicio = fechaInicio.atStartOfDay();
        LocalDateTime fin = fechaFin.atTime(23, 59, 59);
        
        var pedidos = pedidoService.buscarPorFechas(inicio, fin);
        
        if (estado != null && !estado.isEmpty()) {
            pedidos = pedidos.stream().filter(p -> p.getEstado().equals(estado)).toList();
            model.addAttribute("estadoFiltro", estado);
        }
        
        model.addAttribute("fechaInicio", fechaInicio);
        model.addAttribute("fechaFin", fechaFin);
        model.addAttribute("pedidos", pedidos);
        
        return "reportes/historial";
    }
}