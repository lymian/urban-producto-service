package com.example.controller;

import java.util.List;
import java.util.Map;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.example.dto.*;
import com.example.model.Categoria;
import com.example.model.Marca;
import com.example.service.ProductoService;

import jakarta.persistence.EntityNotFoundException;
import jakarta.validation.ConstraintViolationException;
import jakarta.validation.Valid;

@RestController
@CrossOrigin(origins = "http://localhost:4200")
@RequestMapping("/productos")
public class ProductoController {

    @Autowired
    private ProductoService servicio;

    @GetMapping
    public List<ProductoResponse> listar() {
        return servicio.listarTodos();
    }

    @GetMapping("/{id}")
    public ResponseEntity<?> obtenerPorId(@PathVariable int id) {
        try {
            ProductoResponse producto = servicio.obtenerPorId(id);
            return ResponseEntity.ok(producto);

        } catch (EntityNotFoundException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(Map.of("error", e.getMessage()));

        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest()
                    .body(Map.of("error", e.getMessage()));

        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of(
                            "error", "Error interno al obtener el producto",
                            "detalle", e.getMessage()));
        }
    }

    @PostMapping
    public ResponseEntity<?> crear(@Valid @RequestBody ProductoRequest request) {
        try {
            // Verificar existencia de marca
            Optional<Marca> marcaOpt = servicio.buscarMarcaPorId(request.getMarcaId());
            if (marcaOpt.isEmpty()) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND)
                        .body(Map.of("error", "La marca con ID " + request.getMarcaId() + " no existe"));
            }

            // Verificar existencia de categoría
            Optional<Categoria> categoriaOpt = servicio.buscarCategoriaPorId(request.getCategoriaId());
            if (categoriaOpt.isEmpty()) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND)
                        .body(Map.of("error", "La categoría con ID " + request.getCategoriaId() + " no existe"));
            }

            // Crear el producto
            ProductoResponse response = servicio.crearProducto(request);
            return ResponseEntity.status(HttpStatus.CREATED).body(response);

        } catch (ConstraintViolationException e) {
            // Errores de validación a nivel de entidad
            List<String> errores = e.getConstraintViolations().stream()
                    .map(v -> v.getPropertyPath() + ": " + v.getMessage())
                    .toList();
            return ResponseEntity.badRequest().body(Map.of("errores", errores));

        } catch (DataIntegrityViolationException e) {
            // Errores de integridad referencial o duplicados
            return ResponseEntity.status(HttpStatus.CONFLICT)
                    .body(Map.of("error",
                            "Violación de integridad de datos: " + e.getMostSpecificCause().getMessage()));

        } catch (Exception e) {
            // Cualquier otro error inesperado
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("error", "Error interno del servidor", "detalle", e.getMessage()));
        }
    }

    @PutMapping("/{id}")
    public ResponseEntity<?> actualizar(@PathVariable int id, @Valid @RequestBody ProductoRequest request) {
        try {
            ProductoResponse actualizado = servicio.actualizarProducto(id, request);
            return ResponseEntity.ok(actualizado);

        } catch (EntityNotFoundException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(Map.of("error", e.getMessage()));

        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest()
                    .body(Map.of("error", e.getMessage()));

        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("error", "Error interno al actualizar producto", "detalle", e.getMessage()));
        }
    }

    @DeleteMapping("/{id}")
    public String eliminar(@PathVariable int id) {
        servicio.eliminarProducto(id);
        return String.format("{\"mensaje\":\"Producto eliminado correctamente\", \"idEliminado\": %d}", id);
    }

    @PutMapping("/{productoId}/tallas/{tallaId}/reducir-stock")
    public ResponseEntity<?> reducirStock(
            @PathVariable int productoId,
            @PathVariable int tallaId,
            @RequestParam int cantidad) {

        try {
            if (cantidad <= 0) {
                return ResponseEntity.badRequest()
                        .body(Map.of("error", "La cantidad a reducir debe ser mayor que 0"));
            }

            servicio.reducirStock(productoId, tallaId, cantidad);
            return ResponseEntity.ok(Map.of("mensaje", "Stock reducido correctamente"));

        } catch (EntityNotFoundException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(Map.of("error", e.getMessage()));

        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest()
                    .body(Map.of("error", e.getMessage()));

        } catch (IllegalStateException e) {
            return ResponseEntity.status(HttpStatus.CONFLICT)
                    .body(Map.of("error", e.getMessage()));

        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of(
                            "error", "Error interno al reducir el stock",
                            "detalle", e.getMessage()));
        }
    }

    @GetMapping("/categorias")
    public ResponseEntity<?> listarCategorias() {
        List<Categoria> categorias = servicio.listaCategorias();

        if (categorias.isEmpty()) {
            return ResponseEntity.status(HttpStatus.NO_CONTENT).body("No hay categorías registradas");
        }

        return ResponseEntity.ok(categorias);
    }

    @GetMapping("/estado/{estado}")
    public ResponseEntity<?> listarPorEstado(@PathVariable int estado) {
        List<ProductoResponse> productos = servicio.listarPorEstado(estado);

        if (productos.isEmpty()) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(Map.of("mensaje", "No se encontraron productos con estado " + estado));
        }

        return ResponseEntity.ok(productos);
    }

    @GetMapping("/categoria/{categoriaId}")
    public ResponseEntity<?> listarPorCategoria(@PathVariable int categoriaId) {
        List<ProductoResponse> productos = servicio.listarPorCategoria(categoriaId);

        if (productos.isEmpty()) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(Map.of("mensaje", "No se encontraron productos para la categoría " + categoriaId));
        }

        return ResponseEntity.ok(productos);
    }

    @PatchMapping("/{id}/estado")
    public ResponseEntity<?> actualizarEstado(
            @PathVariable int id,
            @Valid @RequestBody EstadoProductoRequest request) {

        try {
            ProductoResponse actualizado = servicio.actualizarEstado(id, request.getEstado());
            return ResponseEntity.ok(actualizado);

        } catch (EntityNotFoundException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(Map.of("error", e.getMessage()));

        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest()
                    .body(Map.of("error", e.getMessage()));

        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("error", "Error interno al actualizar estado", "detalle", e.getMessage()));
        }
    }

}
