package co.edu.usco.pw.emeraldenergy.controller;

import co.edu.usco.pw.emeraldenergy.dto.PedidoDTO;
import co.edu.usco.pw.emeraldenergy.model.Pedido;
import co.edu.usco.pw.emeraldenergy.service.PedidoService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * Controlador REST para la gestión de pedidos.
 * Los clientes crean pedidos y consultan los suyos.
 * Los administradores pueden ver todos y cambiar estados.
 */
@RestController
@RequestMapping("/api/pedidos")
@RequiredArgsConstructor
@Tag(name = "Pedidos", description = "Gestión de órdenes de compra")
@SecurityRequirement(name = "Bearer")
public class PedidoController {

    private final PedidoService pedidoService;

    /**
     * Lista todos los pedidos del sistema. Solo ADMIN.
     * @return lista de DTOs de pedidos
     */
    @Operation(summary = "Listar todos los pedidos (ADMIN)")
    @GetMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<List<PedidoDTO>> listarTodos() {
        List<PedidoDTO> dtos = pedidoService.listarTodos().stream()
                .map(PedidoDTO::from)
                .toList();
        return ResponseEntity.ok(dtos);
    }

    /**
     * Lista los pedidos del cliente autenticado.
     * @param usuarioId ID del usuario (debe coincidir con el token)
     * @return lista de DTOs de pedidos del usuario
     */
    @Operation(summary = "Mis pedidos")
    @GetMapping("/usuario/{usuarioId}")
    @PreAuthorize("hasAnyRole('ADMIN', 'CLIENTE')")
    public ResponseEntity<List<PedidoDTO>> misPedidos(@PathVariable Long usuarioId) {
        List<PedidoDTO> dtos = pedidoService.listarPorUsuario(usuarioId).stream()
                .map(PedidoDTO::from)
                .toList();
        return ResponseEntity.ok(dtos);
    }

    /**
     * Obtiene un pedido por ID.
     * @param id ID del pedido
     * @return DTO del pedido
     */
    @Operation(summary = "Obtener pedido por ID")
    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'CLIENTE')")
    public ResponseEntity<PedidoDTO> obtener(@PathVariable Long id) {
        return ResponseEntity.ok(PedidoDTO.from(pedidoService.obtenerPorId(id)));
    }

    /**
     * Crea un nuevo pedido. El body debe incluir usuario y lista de detalles.
     * @param pedido entidad con los datos del pedido
     * @return DTO del pedido creado con código 201
     */
    @Operation(summary = "Crear pedido")
    @PostMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'CLIENTE')")
    public ResponseEntity<PedidoDTO> crear(@RequestBody Pedido pedido) {
        return ResponseEntity.status(201).body(PedidoDTO.from(pedidoService.crear(pedido)));
    }

    /**
     * Cambia el estado de un pedido. Solo ADMIN.
     * @param id ID del pedido
     * @param body mapa con clave "estado" (ej: "PAGADO")
     * @return DTO del pedido actualizado
     */
    @Operation(summary = "Cambiar estado del pedido (ADMIN)")
    @PutMapping("/{id}/estado")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<PedidoDTO> cambiarEstado(@PathVariable Long id,
                                                    @RequestBody Map<String, String> body) {
        String estado = body.get("estado");
        return ResponseEntity.ok(PedidoDTO.from(pedidoService.cambiarEstado(id, estado)));
    }
}
