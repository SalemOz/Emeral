package co.edu.usco.pw.emeraldenergy;

import co.edu.usco.pw.emeraldenergy.model.Cotizacion;
import co.edu.usco.pw.emeraldenergy.repository.CotizacionRepository;
import co.edu.usco.pw.emeraldenergy.service.CotizacionService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CotizacionServiceTest {

    @Mock
    private CotizacionRepository cotizacionRepository;

    @InjectMocks
    private CotizacionService cotizacionService;

    /**
     * Fórmula esperada:
     *   consumoDiario = consumoMensual / 30
     *   paneles = ceil(consumoDiario / (0.40 * 5.0 * 0.80))
     *   costo   = paneles * 450
     *
     * Para 300 kWh/mes:
     *   consumoDiario = 10 kWh
     *   paneles = ceil(10 / 1.6) = ceil(6.25) = 7
     *   costo = 7 * 450 = 3150
     */
    @Test
    void calcularYGuardar_aplicaFormulaCorricamente() {
        Cotizacion cotizacion = new Cotizacion();
        cotizacion.setConsumoKwh(BigDecimal.valueOf(300));

        when(cotizacionRepository.save(any(Cotizacion.class))).thenAnswer(inv -> inv.getArgument(0));

        Cotizacion resultado = cotizacionService.calcularYGuardar(cotizacion);

        assertThat(resultado.getPanelesRecomendados()).isEqualTo(7);
        assertThat(resultado.getCostoEstimado()).isEqualByComparingTo(BigDecimal.valueOf(3150.00));
        assertThat(resultado.getEstado()).isEqualTo("PENDIENTE");
    }

    @Test
    void calcularYGuardar_redondearHaciaArribaConsumoExacto() {
        // 150 kWh/mes → consumoDiario=5 → 5/1.6=3.125 → ceil=4 paneles → costo=1800
        Cotizacion cotizacion = new Cotizacion();
        cotizacion.setConsumoKwh(BigDecimal.valueOf(150));

        when(cotizacionRepository.save(any(Cotizacion.class))).thenAnswer(inv -> inv.getArgument(0));

        Cotizacion resultado = cotizacionService.calcularYGuardar(cotizacion);

        assertThat(resultado.getPanelesRecomendados()).isEqualTo(4);
        assertThat(resultado.getCostoEstimado()).isEqualByComparingTo(BigDecimal.valueOf(1800.00));
    }

    @Test
    void calcularYGuardar_guardaEnRepositorio() {
        Cotizacion cotizacion = new Cotizacion();
        cotizacion.setConsumoKwh(BigDecimal.valueOf(240));

        when(cotizacionRepository.save(any(Cotizacion.class))).thenAnswer(inv -> inv.getArgument(0));

        cotizacionService.calcularYGuardar(cotizacion);

        verify(cotizacionRepository).save(cotizacion);
    }
}
