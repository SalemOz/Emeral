package co.edu.usco.pw.emeraldenergy.controller;

import co.edu.usco.pw.emeraldenergy.service.ReporteService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Controlador REST para la generación de reportes en PDF con JasperReports.
 * Las plantillas .jrxml se encuentran en {@code src/main/resources/reports/}.
 * Todos los endpoints requieren rol ADMIN.
 */
@RestController
@RequestMapping("/api/reportes")
@RequiredArgsConstructor
@Tag(name = "Reportes", description = "Generación de reportes PDF con JasperReports — solo ADMIN")
@SecurityRequirement(name = "Bearer")
@PreAuthorize("hasRole('ADMIN')")
public class ReporteController {

    private final ReporteService reporteService;

    /**
     * Genera y descarga el reporte de ventas en formato PDF.
     * Incluye todos los pedidos en estado PAGADO o ENTREGADO con total acumulado.
     *
     * @return PDF generado con JasperReports a partir de la plantilla reporte-ventas.jrxml
     */
    @Operation(summary = "Descargar reporte de ventas en PDF",
               description = "Genera un PDF con todos los pedidos PAGADO/ENTREGADO usando JasperReports")
    @GetMapping("/ventas/pdf")
    public ResponseEntity<byte[]> reporteVentas() {
        byte[] pdf = reporteService.generarReporteVentas();
        return ResponseEntity.ok()
                .contentType(MediaType.APPLICATION_PDF)
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"reporte-ventas.pdf\"")
                .body(pdf);
    }

    /**
     * Genera y descarga el reporte de stock de productos activos en formato PDF.
     * Incluye nombre, marca, unidades disponibles, precio y potencia de cada producto.
     *
     * @return PDF generado con JasperReports a partir de la plantilla reporte-stock.jrxml
     */
    @Operation(summary = "Descargar reporte de stock en PDF",
               description = "Genera un PDF con todos los productos activos usando JasperReports")
    @GetMapping("/stock/pdf")
    public ResponseEntity<byte[]> reporteStock() {
        byte[] pdf = reporteService.generarReporteStock();
        return ResponseEntity.ok()
                .contentType(MediaType.APPLICATION_PDF)
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"reporte-stock.pdf\"")
                .body(pdf);
    }
}
