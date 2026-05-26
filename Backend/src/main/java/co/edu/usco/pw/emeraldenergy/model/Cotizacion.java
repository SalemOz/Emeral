package co.edu.usco.pw.emeraldenergy.model;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Entidad que representa una cotización generada para un cliente.
 * A partir del consumo mensual en kWh, el sistema calcula cuántos paneles
 * necesita el cliente y el costo estimado de la instalación.
 */
@Entity
@Table(name = "cotizaciones")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Cotizacion {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "usuario_id")
    private Usuario usuario;

    /** Consumo mensual del cliente en kWh */
    @Column(name = "consumo_kwh", precision = 8, scale = 2)
    private BigDecimal consumoKwh;

    /** Número de paneles recomendados según el consumo */
    @Column(name = "paneles_recomendados")
    private Integer panelesRecomendados;

    /** Costo total estimado de la instalación */
    @Column(name = "costo_estimado", precision = 10, scale = 2)
    private BigDecimal costoEstimado;

    /** Estado de la cotización: PENDIENTE, ACEPTADA, RECHAZADA */
    @Column(nullable = false, length = 30)
    private String estado = "PENDIENTE";

    @Column(columnDefinition = "TEXT")
    private String notas;

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @PrePersist
    protected void onCreate() {
        this.createdAt = LocalDateTime.now();
    }
}
