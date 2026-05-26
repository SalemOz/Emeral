package co.edu.usco.pw.emeraldenergy;

import co.edu.usco.pw.emeraldenergy.exception.ResourceNotFoundException;
import co.edu.usco.pw.emeraldenergy.model.DetallePedido;
import co.edu.usco.pw.emeraldenergy.model.Pedido;
import co.edu.usco.pw.emeraldenergy.model.Producto;
import co.edu.usco.pw.emeraldenergy.repository.PedidoRepository;
import co.edu.usco.pw.emeraldenergy.repository.ProductoRepository;
import co.edu.usco.pw.emeraldenergy.service.PedidoService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class PedidoServiceTest {

    @Mock
    private PedidoRepository pedidoRepository;

    @Mock
    private ProductoRepository productoRepository;

    @InjectMocks
    private PedidoService pedidoService;

    private Producto productoConStock(int stock) {
        Producto p = new Producto();
        p.setId(1L);
        p.setNombre("Panel 400W");
        p.setPrecio(BigDecimal.valueOf(450));
        p.setStock(stock);
        p.setActivo(true);
        return p;
    }

    @Test
    void crear_conStockSuficienteGuardaElPedido() {
        Producto producto = productoConStock(10);

        DetallePedido detalle = new DetallePedido();
        detalle.setProducto(producto);
        detalle.setCantidad(2);
        detalle.setPrecioUnitario(BigDecimal.valueOf(450));

        Pedido pedido = new Pedido();
        pedido.setDetalles(new ArrayList<>(List.of(detalle)));

        when(productoRepository.findById(1L)).thenReturn(Optional.of(producto));
        when(productoRepository.save(any(Producto.class))).thenAnswer(inv -> inv.getArgument(0));
        when(pedidoRepository.save(any(Pedido.class))).thenAnswer(inv -> inv.getArgument(0));

        Pedido resultado = pedidoService.crear(pedido);

        assertThat(resultado.getEstado()).isEqualTo("PENDIENTE");
        assertThat(resultado.getTotal()).isEqualByComparingTo(BigDecimal.valueOf(900));
        verify(pedidoRepository).save(pedido);
    }

    @Test
    void crear_conStockInsuficienteLanzaExcepcion() {
        Producto producto = productoConStock(1);

        DetallePedido detalle = new DetallePedido();
        detalle.setProducto(producto);
        detalle.setCantidad(5);
        detalle.setPrecioUnitario(BigDecimal.valueOf(450));

        Pedido pedido = new Pedido();
        pedido.setDetalles(new ArrayList<>(List.of(detalle)));

        when(productoRepository.findById(1L)).thenReturn(Optional.of(producto));

        assertThatThrownBy(() -> pedidoService.crear(pedido))
                .isInstanceOf(RuntimeException.class)
                .hasMessageContaining("Stock insuficiente");
    }

    @Test
    void cambiarEstado_actualizaElEstadoCorrectamente() {
        Pedido pedido = new Pedido();
        pedido.setId(1L);
        pedido.setEstado("PENDIENTE");

        when(pedidoRepository.findById(1L)).thenReturn(Optional.of(pedido));
        when(pedidoRepository.save(any(Pedido.class))).thenAnswer(inv -> inv.getArgument(0));

        Pedido resultado = pedidoService.cambiarEstado(1L, "pagado");

        assertThat(resultado.getEstado()).isEqualTo("PAGADO");
        verify(pedidoRepository).save(pedido);
    }

    @Test
    void cambiarEstado_lanzaExcepcionSiPedidoNoExiste() {
        when(pedidoRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> pedidoService.cambiarEstado(99L, "PAGADO"))
                .isInstanceOf(ResourceNotFoundException.class);
    }
}
