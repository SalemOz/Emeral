package co.edu.usco.pw.emeraldenergy.service;

import co.edu.usco.pw.emeraldenergy.exception.ResourceNotFoundException;
import co.edu.usco.pw.emeraldenergy.model.DetallePedido;
import co.edu.usco.pw.emeraldenergy.model.Pedido;
import co.edu.usco.pw.emeraldenergy.model.Producto;
import co.edu.usco.pw.emeraldenergy.model.Usuario;
import co.edu.usco.pw.emeraldenergy.repository.PedidoRepository;
import co.edu.usco.pw.emeraldenergy.repository.ProductoRepository;
import co.edu.usco.pw.emeraldenergy.repository.UsuarioRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

/**
 * Servicio que gestiona la lógica de negocio de los pedidos.
 * El método crearPedido es transaccional para garantizar la consistencia
 * del stock al registrar los detalles.
 */
@Service
@RequiredArgsConstructor
public class PedidoService {

    private final PedidoRepository pedidoRepository;
    private final ProductoRepository productoRepository;
    private final UsuarioRepository usuarioRepository;

    /**
     * Devuelve todos los pedidos del sistema sin filtrar por estado ni usuario.
     * @return lista completa de pedidos
     */
    @Transactional(readOnly = true)
    public List<Pedido> listarTodos() {
        return pedidoRepository.findAll();
    }

    /**
     * Devuelve los pedidos de un usuario específico, ordenados por fecha descendente.
     * @param usuarioId ID del usuario propietario de los pedidos
     * @return lista de pedidos del usuario
     */
    @Transactional(readOnly = true)
    public List<Pedido> listarPorUsuario(Long usuarioId) {
        return pedidoRepository.findByUsuario_IdOrderByCreatedAtDesc(usuarioId);
    }

    /**
     * Obtiene un pedido por su ID. Lanza excepción si no existe.
     * @param id identificador del pedido
     * @return pedido encontrado
     * @throws ResourceNotFoundException si el pedido no existe
     */
    @Transactional(readOnly = true)
    public Pedido obtenerPorId(Long id) {
        return pedidoRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Pedido no encontrado con ID: " + id));
    }

    /**
     * Crea un pedido completo, valida stock y calcula el total.
     * @param pedido objeto con usuario y lista de detalles
     * @return Pedido guardado en la base de datos
     */
    @Transactional
    public Pedido crear(Pedido pedido) {
        // Cargar el usuario completo desde la BD para que el DTO tenga nombre y email
        if (pedido.getUsuario() != null && pedido.getUsuario().getId() != null) {
            Usuario usuario = usuarioRepository.findById(pedido.getUsuario().getId())
                    .orElseThrow(() -> new ResourceNotFoundException(
                            "Usuario no encontrado con ID: " + pedido.getUsuario().getId()));
            pedido.setUsuario(usuario);
        }

        BigDecimal total = BigDecimal.ZERO;

        for (DetallePedido detalle : pedido.getDetalles()) {
            Producto producto = productoRepository.findById(detalle.getProducto().getId())
                    .orElseThrow(() -> new ResourceNotFoundException(
                            "Producto no encontrado con ID: " + detalle.getProducto().getId()));

            if (producto.getStock() < detalle.getCantidad()) {
                throw new RuntimeException("Stock insuficiente para: " + producto.getNombre());
            }

            // Establecer precio actual, producto completo y relación con el pedido
            detalle.setProducto(producto);
            detalle.setPrecioUnitario(producto.getPrecio());
            detalle.setPedido(pedido);

            // Reducir stock
            producto.setStock(producto.getStock() - detalle.getCantidad());
            productoRepository.save(producto);

            total = total.add(detalle.getSubtotal());
        }

        pedido.setTotal(total);
        pedido.setEstado("PENDIENTE");
        return pedidoRepository.save(pedido);
    }

    /**
     * Cambia el estado de un pedido (ej. PENDIENTE → PAGADO → ENVIADO).
     */
    @Transactional
    public Pedido cambiarEstado(Long id, String nuevoEstado) {
        Pedido pedido = obtenerPorId(id);
        pedido.setEstado(nuevoEstado.toUpperCase());
        return pedidoRepository.save(pedido);
    }
}
