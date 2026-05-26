package co.edu.usco.pw.emeraldenergy.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;

/**
 * DTO utilizado por JasperReports para poblar el reporte de ventas.
 * Los campos deben coincidir exactamente con los nombres declarados
 * en el archivo reporte-ventas.jrxml.
 */
@Getter
@NoArgsConstructor
@AllArgsConstructor
public class VentaReporteDTO {

    /** Identificador del pedido. */
    private Long id;

    /** Nombre completo del cliente (nombre + apellido). */
    private String usuario;

    /** Total del pedido formateado como string COP (ej: "$450000"). */
    private String total;

    /** Fecha de creación formateada (ej: "24/05/2026 10:35"). */
    private String fecha;

    /** Estado del pedido (PAGADO, ENTREGADO, etc.). */
    private String estado;
}
