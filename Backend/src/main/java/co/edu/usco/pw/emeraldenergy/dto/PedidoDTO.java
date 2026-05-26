package co.edu.usco.pw.emeraldenergy.dto;

import co.edu.usco.pw.emeraldenergy.model.Pedido;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

/**
 * DTO de un pedido completo.
 * Evita ciclos de serialización Jackson usando DTOs anidados en lugar de entidades directas.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class PedidoDTO {

    private Long id;
    private UsuarioResumenDTO usuario;
    private String estado;
    private BigDecimal total;
    private String direccionEnvio;
    private String metodoPago;
    private LocalDateTime createdAt;
    private List<DetallePedidoDTO> detalles;

    /**
     * Convierte una entidad Pedido a su representación DTO.
     * @param pedido entidad a convertir
     * @return DTO sin referencias circulares
     */
    public static PedidoDTO from(Pedido pedido) {
        PedidoDTO dto = new PedidoDTO();
        dto.setId(pedido.getId());
        dto.setUsuario(pedido.getUsuario() != null
                ? UsuarioResumenDTO.from(pedido.getUsuario())
                : null);
        dto.setEstado(pedido.getEstado());
        dto.setTotal(pedido.getTotal());
        dto.setDireccionEnvio(pedido.getDireccionEnvio());
        dto.setMetodoPago(pedido.getMetodoPago());
        dto.setCreatedAt(pedido.getCreatedAt());
        dto.setDetalles(pedido.getDetalles() != null
                ? pedido.getDetalles().stream()
                        .map(DetallePedidoDTO::from)
                        .collect(Collectors.toList())
                : List.of());
        return dto;
    }
}
