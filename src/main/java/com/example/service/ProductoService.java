package com.example.service;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.example.dto.*;
import com.example.model.*;
import com.example.repository.*;

import jakarta.persistence.EntityNotFoundException;
import jakarta.transaction.Transactional;

@Service
public class ProductoService {

    @Autowired
    private IProductoRepository repoProducto;

    @Autowired
    private IMarcaRepository repoMarca;

    @Autowired
    private ICategoriaRepository repoCategoria;

    @Autowired
    private ITallaRepository repoTalla;

    public List<ProductoResponse> listarTodos() {
        return repoProducto.findAll().stream()
                .map(this::convertirAResponse)
                .collect(Collectors.toList());
    }

    public ProductoResponse obtenerPorId(int id) {
        if (id <= 0)
            throw new IllegalArgumentException("El ID del producto debe ser mayor que 0");

        Producto producto = repoProducto.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Producto con ID " + id + " no encontrado"));

        return convertirAResponse(producto);
    }

    public ProductoResponse crearProducto(ProductoRequest request) {
        Marca marca = repoMarca.findById(request.getMarcaId()).orElseThrow();
        Categoria categoria = repoCategoria.findById(request.getCategoriaId()).orElseThrow();

        Producto p = new Producto();
        p.setNombre(request.getNombre());
        p.setDescripcion(request.getDescripcion());
        p.setPrecio(request.getPrecio());
        p.setMarca(marca);
        p.setCategoria(categoria);
        p.setEstado(1);

        List<Talla> tallas = request.getTallas().stream().map(t -> {
            Talla talla = new Talla();
            talla.setNumero(t.getNumero());
            talla.setStock(t.getStock());
            talla.setProducto(p);
            return talla;
        }).collect(Collectors.toList());

        p.setTallas(tallas);
        repoProducto.save(p);

        ProductoResponse res = convertirAResponse(p);
        return res;
    }

    @Transactional
    public ProductoResponse actualizarProducto(int id, ProductoRequest request) {

        // 🔹 Buscar producto existente
        Producto producto = repoProducto.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Producto con ID " + id + " no encontrado"));

        // 🔹 Validar marca y categoría
        Marca marca = repoMarca.findById(request.getMarcaId())
                .orElseThrow(
                        () -> new EntityNotFoundException("Marca con ID " + request.getMarcaId() + " no encontrada"));

        Categoria categoria = repoCategoria.findById(request.getCategoriaId())
                .orElseThrow(() -> new EntityNotFoundException(
                        "Categoría con ID " + request.getCategoriaId() + " no encontrada"));

        // 🔹 Validaciones básicas
        if (request.getPrecio() <= 0)
            throw new IllegalArgumentException("El precio debe ser mayor a 0");
        if (request.getTallas() == null || request.getTallas().isEmpty())
            throw new IllegalArgumentException("Debe especificar al menos una talla");

        // 🔹 Actualizar datos principales del producto
        producto.setNombre(request.getNombre());
        producto.setDescripcion(request.getDescripcion());
        producto.setPrecio(request.getPrecio());
        producto.setMarca(marca);
        producto.setCategoria(categoria);

        // -----------------------------------------------------------
        // 🔹 Lógica de actualización segura de tallas
        // -----------------------------------------------------------

        // Tallas existentes en BD
        List<Talla> tallasExistentes = new ArrayList<>(producto.getTallas());

        // Mapeamos las tallas del request por su número (clave natural)
        Map<Integer, TallaRequest> tallasRequestMap = request.getTallas().stream()
                .collect(Collectors.toMap(TallaRequest::getNumero, t -> t, (a, b) -> b));

        // 1️⃣ Actualizar o mantener tallas existentes
        for (Talla tallaExistente : tallasExistentes) {
            TallaRequest tallaReq = tallasRequestMap.get(tallaExistente.getNumero());
            if (tallaReq != null) {
                // Actualizamos stock si la talla existe en el request
                tallaExistente.setStock(tallaReq.getStock());
                // Quitamos del mapa las tallas ya procesadas
                tallasRequestMap.remove(tallaExistente.getNumero());
            }
        }

        // 2️⃣ Agregar nuevas tallas (las que quedaron en el mapa)
        for (TallaRequest nuevaReq : tallasRequestMap.values()) {
            Talla nuevaTalla = new Talla();
            nuevaTalla.setNumero(nuevaReq.getNumero());
            nuevaTalla.setStock(nuevaReq.getStock());
            nuevaTalla.setProducto(producto);
            producto.getTallas().add(nuevaTalla);
        }

        // 3️⃣ Eliminar tallas que ya no se envían (opcional, configurable)
        // Solo eliminamos si la talla no está en el nuevo request
        // List<Talla> tallasAEliminar = tallasExistentes.stream()
        // .filter(t -> request.getTallas().stream()
        // .noneMatch(req -> req.getNumero().equals(t.getNumero())))
        // .collect(Collectors.toList());

        // for (Talla tallaEliminar : tallasAEliminar) {
        // ⚠️ Antes de eliminar, podrías validar que no esté en un pedido activo
        // producto.getTallas().remove(tallaEliminar);
        // }

        // 🔹 Guardar cambios
        repoProducto.save(producto);

        return convertirAResponse(producto);
    }

    public void eliminarProducto(int id) {
        repoProducto.deleteById(id);
    }

    private ProductoResponse convertirAResponse(Producto p) {
        ProductoResponse res = new ProductoResponse();
        res.setId(p.getId());
        res.setNombre(p.getNombre());
        res.setDescripcion(p.getDescripcion());
        res.setPrecio(p.getPrecio());
        res.setMarca(p.getMarca().getNombre());
        res.setCategoria(p.getCategoria().getNombre());

        List<TallaResponse> tallas = p.getTallas().stream()
                .map(t -> {
                    TallaResponse tr = new TallaResponse();
                    tr.setId(t.getId()); // ✅ importante
                    tr.setNumero(t.getNumero());
                    tr.setStock(t.getStock());
                    return tr;
                }).collect(Collectors.toList());

        res.setTallas(tallas);
        res.setEstado(p.getEstado());
        return res;
    }

    @Transactional
    public void reducirStock(int productoId, int tallaId, int cantidad) {
        if (productoId <= 0 || tallaId <= 0)
            throw new IllegalArgumentException("Los IDs del producto y talla deben ser mayores que 0");

        if (cantidad <= 0)
            throw new IllegalArgumentException("La cantidad debe ser mayor que 0");

        repoProducto.findById(productoId)
                .orElseThrow(() -> new EntityNotFoundException("Producto con ID " + productoId + " no encontrado"));

        Talla talla = repoTalla.findById(tallaId)
                .orElseThrow(() -> new EntityNotFoundException("Talla con ID " + tallaId + " no encontrada"));

        // Validar relación
        if (talla.getProducto() == null || talla.getProducto().getId() != productoId) {
            throw new IllegalArgumentException("La talla no pertenece al producto especificado");
        }

        // Validar stock
        if (talla.getStock() < cantidad) {
            throw new IllegalStateException(
                    "Stock insuficiente: disponible " + talla.getStock() + ", solicitado " + cantidad);
        }

        // Reducir y guardar
        talla.setStock(talla.getStock() - cantidad);
        repoTalla.save(talla);
    }

    public List<ProductoResponse> listarPorEstado(int estado) {
        List<Producto> productos = repoProducto.findByEstado(estado);
        return productos.stream()
                .map(this::convertirAResponse)
                .collect(Collectors.toList());
    }

    public List<ProductoResponse> listarPorCategoria(int categoriaId) {
        List<Producto> productos = repoProducto.findByCategoriaId(categoriaId);
        return productos.stream()
                .map(this::convertirAResponse)
                .collect(Collectors.toList());
    }

    @Transactional
    public ProductoResponse actualizarEstado(int productoId, int nuevoEstado) {
        Producto producto = repoProducto.findById(productoId)
                .orElseThrow(() -> new EntityNotFoundException("Producto con ID " + productoId + " no encontrado"));

        producto.setEstado(nuevoEstado);
        repoProducto.save(producto);

        return convertirAResponse(producto);
    }

    public List<Categoria> listaCategorias() {
        return repoCategoria.findAll();
    }

    public Optional<Marca> buscarMarcaPorId(int id) {
        return repoMarca.findById(id);
    }

    public Optional<Categoria> buscarCategoriaPorId(int id) {
        return repoCategoria.findById(id);
    }

}
