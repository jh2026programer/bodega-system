package com.bodega.sistema.service;

import com.bodega.sistema.model.Factura;
import com.bodega.sistema.model.Pedido;
import com.bodega.sistema.repository.FacturaRepository;
import com.itextpdf.text.*;
import com.itextpdf.text.pdf.PdfPCell;
import com.itextpdf.text.pdf.PdfPTable;
import com.itextpdf.text.pdf.PdfWriter;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import jakarta.servlet.http.HttpServletResponse;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.time.format.DateTimeFormatter;
import java.util.Optional;

@Service
public class FacturaService {
    
    @Autowired
    private FacturaRepository facturaRepository;
    
    private static int correlativo = 1;
    
    public String generarNumeroFactura() {
        Optional<Factura> ultimaFactura = facturaRepository.findTopByOrderByIdDesc();
        if (ultimaFactura.isPresent()) {
            String ultimoNumero = ultimaFactura.get().getNumeroFactura();
            int numero = Integer.parseInt(ultimoNumero.substring(4));
            correlativo = numero + 1;
        }
        return "FAC-" + String.format("%08d", correlativo);
    }
    
    public Factura generarFactura(Pedido pedido) {
        String numeroFactura = generarNumeroFactura();
        Factura factura = new Factura(numeroFactura, pedido, pedido.getTotal());
        return facturaRepository.save(factura);
    }
    
    public Optional<Factura> buscarPorPedidoId(Long pedidoId) {
        return facturaRepository.findByPedidoId(pedidoId);
    }
    
    public void generarPDF(Factura factura, HttpServletResponse response) throws DocumentException, IOException {
        Pedido pedido = factura.getPedido();
        
        response.setContentType("application/pdf");
        response.setHeader("Content-Disposition", "attachment; filename=factura_" + factura.getNumeroFactura() + ".pdf");
        
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        Document document = new Document(PageSize.A4);
        PdfWriter.getInstance(document, baos);
        document.open();
        
        // Título
        Font titleFont = new Font(Font.FontFamily.HELVETICA, 18, Font.BOLD);
        Paragraph title = new Paragraph("FACTURA DE VENTA", titleFont);
        title.setAlignment(Element.ALIGN_CENTER);
        document.add(title);
        document.add(Chunk.NEWLINE);
        
        // Información de la empresa
        Font boldFont = new Font(Font.FontFamily.HELVETICA, 10, Font.BOLD);
        Font normalFont = new Font(Font.FontFamily.HELVETICA, 10);
        
        Paragraph empresa = new Paragraph();
        empresa.add(new Chunk("BODEGA MAYORISTA S.A.S.\n", boldFont));
        empresa.add(new Chunk("NIT: 900.123.456-7\n", normalFont));
        empresa.add(new Chunk("Dirección: Cra 33 #48-52, Cabecera, Bucaramanga\n", normalFont));
        empresa.add(new Chunk("Teléfono: (607) 678-9012\n", normalFont));
        empresa.add(new Chunk("Email: ventas@bodegamayorista.com\n", normalFont));
        document.add(empresa);
        document.add(Chunk.NEWLINE);
        
        // Información de la factura
        Paragraph infoFactura = new Paragraph();
        infoFactura.add(new Chunk("Factura N°: ", boldFont));
        infoFactura.add(new Chunk(factura.getNumeroFactura() + "\n", normalFont));
        infoFactura.add(new Chunk("Fecha: ", boldFont));
        infoFactura.add(new Chunk(factura.getFechaEmision().format(DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm")) + "\n", normalFont));
        document.add(infoFactura);
        document.add(Chunk.NEWLINE);
        
        // Información del cliente
        Paragraph cliente = new Paragraph();
        cliente.add(new Chunk("DATOS DEL CLIENTE\n", boldFont));
        cliente.add(new Chunk("Nombre: ", boldFont));
        cliente.add(new Chunk(pedido.getCliente().getNombre() + "\n", normalFont));
        if (pedido.getCliente().getRucCedula() != null) {
            cliente.add(new Chunk(pedido.getCliente().getTipoCliente().equals("EMPRESA") ? "RUC: " : "Cédula: ", boldFont));
            cliente.add(new Chunk(pedido.getCliente().getRucCedula() + "\n", normalFont));
        }
        document.add(cliente);
        document.add(Chunk.NEWLINE);
        
        // Tabla de productos
        PdfPTable table = new PdfPTable(4);
        table.setWidthPercentage(100);
        table.setSpacingBefore(10f);
        table.setSpacingAfter(10f);
        
        // Encabezados
        String[] headers = {"Producto", "Cantidad", "Precio Unit.", "Subtotal"};
        for (String header : headers) {
            PdfPCell cell = new PdfPCell(new Phrase(header, boldFont));
            cell.setBackgroundColor(BaseColor.LIGHT_GRAY);
            cell.setHorizontalAlignment(Element.ALIGN_CENTER);
            table.addCell(cell);
        }
        
        // Productos
        for (var detalle : pedido.getDetalles()) {
            table.addCell(detalle.getProducto().getNombre());
            table.addCell(detalle.getCantidad().toString());
            table.addCell("$" + detalle.getPrecioUnitario());
            table.addCell("$" + detalle.getSubtotal());
        }
        
        document.add(table);
        
        // Totales
        Paragraph totales = new Paragraph();
        totales.setAlignment(Element.ALIGN_RIGHT);
        totales.add(new Chunk("Subtotal: $" + pedido.getSubtotal() + "\n", normalFont));
        if (pedido.getCostoEnvio() > 0) {
            totales.add(new Chunk("Costo Envío: $" + pedido.getCostoEnvio() + "\n", normalFont));
        }
        totales.add(new Chunk("TOTAL: $" + pedido.getTotal() + "\n", new Font(Font.FontFamily.HELVETICA, 14, Font.BOLD)));
        document.add(totales);
        
        document.close();
        
        // Escribir el PDF en la respuesta
        response.getOutputStream().write(baos.toByteArray());
        response.getOutputStream().flush();
    }
}