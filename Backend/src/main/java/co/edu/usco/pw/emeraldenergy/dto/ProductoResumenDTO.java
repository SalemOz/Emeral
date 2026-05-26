package co.edu.usco.pw.emeraldenergy.dto;

import co.edu.usco.pw.emeraldenergy.model.Producto;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * DTO con los datos mínimos del producto que se devuelven dentro de un detalle de pedido.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class ProductoResumenDTO {

    private Long id;
    private String nombre;

    public static ProductoResumenDTO from(Producto producto) {
        return new ProductoResumenDTO(
                producto.getId(),
                producto.getNombre()
        );
    }
}
