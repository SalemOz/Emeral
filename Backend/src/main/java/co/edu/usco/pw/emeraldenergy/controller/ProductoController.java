package co.edu.usco.pw.emeraldenergy.controller;

import co.edu.usco.pw.emeraldenergy.model.Producto;
import co.edu.usco.pw.emeraldenergy.service.ProductoService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * Controlador REST para la gestión de productos (paneles solares).
 *
 * <p>Endpoints públicos: GET /api/productos, GET /api/productos/{id}, GET /api/productos/buscar</p>
 * <p>Endpoints protegidos: POST, PUT, DELETE requieren rol ADMIN o VENDEDOR</p>
 */
@RestController
@RequestMapping("/api/productos")
@RequiredArgsConstructor
@Tag(name = "Productos", description = "CRUD de paneles solares y productos")
public class ProductoController {

    private final ProductoService productoService;

    /**
     * Lista todos los productos activos con paginación y ordenamiento.
     * @param page número de página (default 0)
     * @param size elementos por página (default 12)
     */
    @Operation(summary = "Listar productos activos")
    @GetMapping
    public ResponseEntity<Page<Producto>> listar(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "12") int size) {

        PageRequest pageable = PageRequest.of(page, size, Sort.by("nombre").ascending());
        return ResponseEntity.ok(productoService.listarActivos(pageable));
    }

    /**
     * Obtiene el detalle de un producto por su ID.
     */
    @Operation(summary = "Obtener producto por ID")
    @GetMapping("/{id}")
    public ResponseEntity<Producto> obtener(@PathVariable Long id) {
        return ResponseEntity.ok(productoService.obtenerPorId(id));
    }

    /**
     * Busca productos por nombre o descripción.
     * @param q texto de búsqueda
     */
    @Operation(summary = "Buscar productos por texto")
    @GetMapping("/buscar")
    public ResponseEntity<List<Producto>> buscar(@RequestParam String q) {
        return ResponseEntity.ok(productoService.buscar(q));
    }

    /**
     * Crea un nuevo producto. Solo ADMIN o VENDEDOR.
     */
    @Operation(summary = "Crear producto", security = @SecurityRequirement(name = "Bearer"))
    @PostMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'VENDEDOR')")
    public ResponseEntity<Producto> crear(@Valid @RequestBody Producto producto) {
        return ResponseEntity.status(201).body(productoService.crear(producto));
    }

    /**
     * Actualiza un producto existente. Solo ADMIN o VENDEDOR.
     */
    @Operation(summary = "Actualizar producto", security = @SecurityRequirement(name = "Bearer"))
    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'VENDEDOR')")
    public ResponseEntity<Producto> actualizar(@PathVariable Long id,
                                               @Valid @RequestBody Producto datos) {
        return ResponseEntity.ok(productoService.actualizar(id, datos));
    }

    /**
     * Desactiva (soft delete) un producto. Solo ADMIN.
     */
    @Operation(summary = "Desactivar producto", security = @SecurityRequirement(name = "Bearer"))
    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> desactivar(@PathVariable Long id) {
        productoService.desactivar(id);
        return ResponseEntity.noContent().build();
    }
}
