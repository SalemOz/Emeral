package co.edu.usco.pw.emeraldenergy.service;

import co.edu.usco.pw.emeraldenergy.exception.ResourceNotFoundException;
import co.edu.usco.pw.emeraldenergy.model.Producto;
import co.edu.usco.pw.emeraldenergy.repository.ProductoRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * Servicio que contiene la lógica de negocio para la gestión de productos (paneles solares).
 */
@Service
@RequiredArgsConstructor
public class ProductoService {

    private final ProductoRepository productoRepository;

    /**
     * Obtiene todos los productos activos con paginación.
     */
    public Page<Producto> listarActivos(Pageable pageable) {
        return productoRepository.findByActivoTrue(pageable);
    }

    /**
     * Busca un producto por ID. Lanza excepción si no existe o está inactivo.
     */
    public Producto obtenerPorId(Long id) {
        return productoRepository.findById(id)
                .filter(Producto::getActivo)
                .orElseThrow(() -> new ResourceNotFoundException("Producto no encontrado con ID: " + id));
    }

    /**
     * Busca productos por texto en nombre o descripción.
     */
    public List<Producto> buscar(String query) {
        return productoRepository.buscarPorTexto(query);
    }

    /**
     * Crea un nuevo producto en la base de datos.
     */
    public Producto crear(Producto producto) {
        producto.setActivo(true);
        return productoRepository.save(producto);
    }

    /**
     * Actualiza los datos de un producto existente.
     */
    public Producto actualizar(Long id, Producto datos) {
        Producto producto = obtenerPorId(id);
        producto.setNombre(datos.getNombre());
        producto.setDescripcion(datos.getDescripcion());
        producto.setPrecio(datos.getPrecio());
        producto.setStock(datos.getStock());
        producto.setPotenciaWatts(datos.getPotenciaWatts());
        producto.setEficiencia(datos.getEficiencia());
        producto.setGarantiaAnios(datos.getGarantiaAnios());
        producto.setMarca(datos.getMarca());
        producto.setImagenUrl(datos.getImagenUrl());
        producto.setCategoria(datos.getCategoria());
        return productoRepository.save(producto);
    }

    /**
     * Desactiva un producto (soft delete).
     */
    public void desactivar(Long id) {
        Producto producto = obtenerPorId(id);
        producto.setActivo(false);
        productoRepository.save(producto);
    }
}
