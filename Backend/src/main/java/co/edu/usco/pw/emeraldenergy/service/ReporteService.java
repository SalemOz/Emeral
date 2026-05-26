package co.edu.usco.pw.emeraldenergy.service;

import co.edu.usco.pw.emeraldenergy.dto.ProductoReporteDTO;
import co.edu.usco.pw.emeraldenergy.dto.VentaReporteDTO;
import co.edu.usco.pw.emeraldenergy.model.Pedido;
import co.edu.usco.pw.emeraldenergy.model.Producto;
import co.edu.usco.pw.emeraldenergy.repository.PedidoRepository;
import co.edu.usco.pw.emeraldenergy.repository.ProductoRepository;
import lombok.RequiredArgsConstructor;
import net.sf.jasperreports.engine.*;
import net.sf.jasperreports.engine.data.JRBeanCollectionDataSource;
import org.springframework.stereotype.Service;

import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Servicio que genera reportes en formato PDF usando JasperReports 6.20.6.
 * Las plantillas se encuentran en src/main/resources/reports/*.jrxml.
 */
@Service
@RequiredArgsConstructor
public class ReporteService {

    private final PedidoRepository pedidoRepository;
    private final ProductoRepository productoRepository;

    private static final Set<String> ESTADOS_VENTA = Set.of("PAGADO", "ENTREGADO");
    private static final DateTimeFormatter FORMATO_FECHA =
            DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

    /**
     * Genera el reporte de ventas como PDF.
     * Incluye todos los pedidos en estado PAGADO o ENTREGADO.
     *
     * @return arreglo de bytes que representa el PDF generado
     */
    public byte[] generarReporteVentas() {
        List<Pedido> pedidos = pedidoRepository.findAll().stream()
                .filter(p -> ESTADOS_VENTA.contains(p.getEstado()))
                .toList();

        List<VentaReporteDTO> datos = pedidos.stream().map(p -> {
            String usuario = p.getUsuario() != null
                    ? p.getUsuario().getNombre() + " " + p.getUsuario().getApellido()
                    : "—";
            String fecha = p.getCreatedAt() != null
                    ? p.getCreatedAt().format(FORMATO_FECHA)
                    : "—";
            BigDecimal total = p.getTotal() != null ? p.getTotal() : BigDecimal.ZERO;
            return new VentaReporteDTO(p.getId(), usuario,
                    "$" + total.toPlainString(), fecha, p.getEstado());
        }).toList();

        BigDecimal totalGeneral = pedidos.stream()
                .map(p -> p.getTotal() != null ? p.getTotal() : BigDecimal.ZERO)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        Map<String, Object> params = new HashMap<>();
        params.put("FECHA_GENERACION", LocalDateTime.now().format(FORMATO_FECHA));
        params.put("TOTAL_GENERAL", "$" + totalGeneral.toPlainString());

        return compilarYExportar("reports/reporte-ventas.jrxml", params, datos);
    }

    /**
     * Genera el reporte de stock como PDF.
     * Incluye todos los productos activos con su información principal.
     *
     * @return arreglo de bytes que representa el PDF generado
     */
    public byte[] generarReporteStock() {
        List<Producto> productos = productoRepository.findAll().stream()
                .filter(Producto::getActivo)
                .toList();

        List<ProductoReporteDTO> datos = productos.stream().map(p ->
                new ProductoReporteDTO(
                        p.getNombre(),
                        p.getMarca() != null ? p.getMarca() : "—",
                        p.getStock(),
                        "$" + p.getPrecio().toPlainString(),
                        p.getPotenciaWatts() != null ? p.getPotenciaWatts() + " W" : "—"
                )
        ).toList();

        Map<String, Object> params = new HashMap<>();
        params.put("FECHA_GENERACION", LocalDateTime.now().format(FORMATO_FECHA));
        params.put("TOTAL_PRODUCTOS", productos.size());

        return compilarYExportar("reports/reporte-stock.jrxml", params, datos);
    }

    /**
     * Carga la plantilla .jrxml desde el classpath, la compila, la rellena con los datos
     * provistos y exporta el resultado como un arreglo de bytes PDF.
     *
     * @param plantilla ruta relativa al classpath (ej: "reports/reporte-ventas.jrxml")
     * @param params    mapa de parámetros inyectados en el reporte
     * @param datos     lista de DTOs que JRBeanCollectionDataSource usará como datasource
     * @return bytes del PDF generado
     */
    private byte[] compilarYExportar(String plantilla,
                                      Map<String, Object> params,
                                      List<?> datos) {
        try (InputStream is = getClass().getClassLoader().getResourceAsStream(plantilla);
             ByteArrayOutputStream out = new ByteArrayOutputStream()) {

            if (is == null) {
                throw new RuntimeException("Plantilla no encontrada en el classpath: " + plantilla);
            }

            JasperReport compiled = JasperCompileManager.compileReport(is);
            JasperPrint print = JasperFillManager.fillReport(
                    compiled, params, new JRBeanCollectionDataSource(datos));
            JasperExportManager.exportReportToPdfStream(print, out);
            return out.toByteArray();

        } catch (RuntimeException e) {
            throw e;
        } catch (Exception e) {
            throw new RuntimeException("Error al generar el reporte '" + plantilla + "': " + e.getMessage(), e);
        }
    }
}
