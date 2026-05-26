package co.edu.usco.pw.emeraldenergy.service;

import co.edu.usco.pw.emeraldenergy.exception.ResourceNotFoundException;
import co.edu.usco.pw.emeraldenergy.model.Cotizacion;
import co.edu.usco.pw.emeraldenergy.repository.CotizacionRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;

/**
 * Servicio que genera cotizaciones solares basadas en el consumo mensual del cliente.
 *
 * <p>Fórmula de cálculo:</p>
 * <ul>
 *   <li>Consumo diario = consumoMensualKwh / 30</li>
 *   <li>Paneles necesarios = consumo diario / (potencia panel en kW * horas sol promedio)</li>
 *   <li>Costo estimado = paneles * precio promedio por panel</li>
 * </ul>
 */
@Service
@RequiredArgsConstructor
public class CotizacionService {

    private final CotizacionRepository cotizacionRepository;

    // Constantes del cálculo solar
    private static final double HORAS_SOL_PROMEDIO = 5.0;           // Horas pico solares por día
    private static final double POTENCIA_PANEL_KW  = 0.40;          // 400W por panel = 0.4 kW
    private static final double PRECIO_PANEL        = 1_800_000.0;  // COP por panel instalado (~$450 USD)
    private static final double FACTOR_PERDIDAS     = 0.80;         // Eficiencia real del sistema (80%)

    /**
     * Calcula la cotización según el consumo mensual en kWh del cliente.
     * @param cotizacion objeto con consumoKwh y opcionalmente el usuario
     * @return Cotizacion guardada con los valores calculados
     */
    public Cotizacion calcularYGuardar(Cotizacion cotizacion) {
        double consumoMensual = cotizacion.getConsumoKwh().doubleValue();
        double consumoDiario  = consumoMensual / 30.0;

        // Paneles necesarios (con factor de pérdidas del sistema)
        double panelesDouble = consumoDiario / (POTENCIA_PANEL_KW * HORAS_SOL_PROMEDIO * FACTOR_PERDIDAS);
        int paneles = (int) Math.ceil(panelesDouble);  // Redondear hacia arriba

        double costoEstimado = paneles * PRECIO_PANEL;

        cotizacion.setPanelesRecomendados(paneles);
        cotizacion.setCostoEstimado(BigDecimal.valueOf(costoEstimado).setScale(2, RoundingMode.HALF_UP));
        cotizacion.setEstado("PENDIENTE");

        return cotizacionRepository.save(cotizacion);
    }

    /**
     * Obtiene una cotización existente por su ID.
     * @param id identificador de la cotización
     * @return cotización encontrada
     * @throws ResourceNotFoundException si la cotización no existe
     */
    public Cotizacion obtenerPorId(Long id) {
        return cotizacionRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Cotización no encontrada con ID: " + id));
    }
}
