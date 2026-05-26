package co.edu.usco.pw.emeraldenergy.controller;

import co.edu.usco.pw.emeraldenergy.model.Cotizacion;
import co.edu.usco.pw.emeraldenergy.service.CotizacionService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

/**
 * Controlador REST para el cotizador solar.
 * El cliente envía su consumo mensual en kWh y recibe:
 * - Número de paneles recomendados
 * - Costo estimado de la instalación
 */
@RestController
@RequestMapping("/api/cotizaciones")
@RequiredArgsConstructor
@Tag(name = "Cotizaciones", description = "Cotizador de instalación solar")
public class CotizacionController {

    private final CotizacionService cotizacionService;

    /**
     * Genera una cotización a partir del consumo mensual en kWh.
     * Endpoint público — no requiere autenticación.
     *
     * <p>Ejemplo de body:</p>
     * <pre>{ "consumoKwh": 350.0 }</pre>
     */
    @Operation(summary = "Generar cotización solar",
               description = "Calcula paneles necesarios y costo estimado según consumo en kWh")
    @PostMapping
    public ResponseEntity<Cotizacion> calcular(@RequestBody Cotizacion cotizacion) {
        return ResponseEntity.status(201).body(cotizacionService.calcularYGuardar(cotizacion));
    }

    /**
     * Obtiene una cotización existente por ID.
     */
    @Operation(summary = "Ver cotización por ID")
    @GetMapping("/{id}")
    public ResponseEntity<Cotizacion> obtener(@PathVariable Long id) {
        return ResponseEntity.ok(cotizacionService.obtenerPorId(id));
    }
}
