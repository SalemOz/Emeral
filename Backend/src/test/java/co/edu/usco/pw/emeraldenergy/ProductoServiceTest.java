package co.edu.usco.pw.emeraldenergy;

import co.edu.usco.pw.emeraldenergy.exception.ResourceNotFoundException;
import co.edu.usco.pw.emeraldenergy.model.Producto;
import co.edu.usco.pw.emeraldenergy.repository.ProductoRepository;
import co.edu.usco.pw.emeraldenergy.service.ProductoService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ProductoServiceTest {

    @Mock
    private ProductoRepository productoRepository;

    @InjectMocks
    private ProductoService productoService;

    private Producto productoActivo() {
        Producto p = new Producto();
        p.setId(1L);
        p.setNombre("Panel Solar 400W");
        p.setPrecio(BigDecimal.valueOf(450));
        p.setStock(10);
        p.setActivo(true);
        return p;
    }

    @Test
    void listarActivos_devuelveSoloProductosActivos() {
        Producto activo = productoActivo();
        Page<Producto> paginaMock = new PageImpl<>(List.of(activo));
        PageRequest pageable = PageRequest.of(0, 10);
        when(productoRepository.findByActivoTrue(pageable)).thenReturn(paginaMock);

        Page<Producto> resultado = productoService.listarActivos(pageable);

        assertThat(resultado.getContent()).hasSize(1);
        assertThat(resultado.getContent().get(0).getActivo()).isTrue();
        verify(productoRepository).findByActivoTrue(pageable);
    }

    @Test
    void obtenerPorId_lanzaExcepcionSiNoExiste() {
        when(productoRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> productoService.obtenerPorId(99L))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("99");
    }

    @Test
    void obtenerPorId_lanzaExcepcionSiEstaInactivo() {
        Producto inactivo = productoActivo();
        inactivo.setActivo(false);
        when(productoRepository.findById(1L)).thenReturn(Optional.of(inactivo));

        assertThatThrownBy(() -> productoService.obtenerPorId(1L))
                .isInstanceOf(ResourceNotFoundException.class);
    }

    @Test
    void crear_guardaYDevuelveProductoConActivoTrue() {
        Producto nuevo = new Producto();
        nuevo.setNombre("Panel 500W");
        nuevo.setPrecio(BigDecimal.valueOf(600));
        nuevo.setStock(5);

        when(productoRepository.save(any(Producto.class))).thenAnswer(inv -> inv.getArgument(0));

        Producto resultado = productoService.crear(nuevo);

        assertThat(resultado.getActivo()).isTrue();
        verify(productoRepository).save(nuevo);
    }

    @Test
    void desactivar_cambiaActivoAFalse() {
        Producto producto = productoActivo();
        when(productoRepository.findById(1L)).thenReturn(Optional.of(producto));
        when(productoRepository.save(any(Producto.class))).thenAnswer(inv -> inv.getArgument(0));

        productoService.desactivar(1L);

        ArgumentCaptor<Producto> captor = ArgumentCaptor.forClass(Producto.class);
        verify(productoRepository).save(captor.capture());
        assertThat(captor.getValue().getActivo()).isFalse();
    }
}
