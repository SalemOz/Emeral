package co.edu.usco.pw.emeraldenergy.dto;

import co.edu.usco.pw.emeraldenergy.model.DetallePedido;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

/**
 * DTO de una línea de detalle dentro de un pedido.
 * No contiene referencia al Pedido padre para evitar ciclos de serialización.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class DetallePedidoDTO {

    private Long id;
    private ProductoResumenDTO producto;
    private Integer cantidad;
    private BigDecimal precioUnitario;
    private BigDecimal subtotal;

    public static DetallePedidoDTO from(DetallePedido detalle) {
        return new DetallePedidoDTO(
                detalle.getId(),
                ProductoResumenDTO.from(detalle.getProducto()),
                detalle.getCantidad(),
                detalle.getPrecioUnitario(),
                detalle.getSubtotal()
        );
    }
}
