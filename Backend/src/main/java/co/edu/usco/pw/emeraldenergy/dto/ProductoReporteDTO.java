package co.edu.usco.pw.emeraldenergy.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;

/**
 * DTO utilizado por JasperReports para poblar el reporte de stock.
 * Los campos deben coincidir exactamente con los nombres declarados
 * en el archivo reporte-stock.jrxml.
 */
@Getter
@NoArgsConstructor
@AllArgsConstructor
public class ProductoReporteDTO {

    /** Nombre del producto. */
    private String nombre;

    /** Marca del producto o "—" si no está definida. */
    private String marca;

    /** Unidades disponibles en inventario. */
    private Integer stock;

    /** Precio formateado como string COP (ej: "$1200000"). */
    private String precio;

    /** Potencia del panel en vatios (ej: "400 W") o "—" si no está definida. */
    private String potencia;
}
