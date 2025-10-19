package com.example.config;

import com.example.model.Categoria;
import com.example.model.Marca;
import com.example.model.Producto;
import com.example.model.Talla;
import com.example.repository.ICategoriaRepository;
import com.example.repository.IMarcaRepository;
import com.example.repository.IProductoRepository;

import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.List;

@Configuration
public class DataLoader {

    @Bean
    CommandLineRunner initData(
            ICategoriaRepository categoriaRepository,
            IMarcaRepository marcaRepository,
            IProductoRepository productoRepository) {

        return args -> {

            // Si ya existen productos, se omite la carga inicial
            if (productoRepository.count() > 0) {
                System.out.println("📦 Los datos iniciales ya existen. El DataLoader no se ejecutará.");
                return;
            }

            // ✅ Crear Categorías
            Categoria deportiva = new Categoria();
            deportiva.setNombre("Deportiva");

            Categoria casual = new Categoria();
            casual.setNombre("Casual");

            Categoria formal = new Categoria();
            formal.setNombre("Formal");

            categoriaRepository.saveAll(List.of(deportiva, casual, formal));

            // ✅ Crear Marcas
            Marca nike = new Marca();
            nike.setNombre("Nike");

            Marca adidas = new Marca();
            adidas.setNombre("Adidas");

            Marca puma = new Marca();
            puma.setNombre("Puma");

            marcaRepository.saveAll(List.of(nike, adidas, puma));

            // ✅ Crear Productos
            Producto prod1 = new Producto();
            prod1.setNombre("Nike Air Zoom Pegasus 40");
            prod1.setDescripcion("Zapatillas de running con amortiguación reactiva.");
            prod1.setPrecio(499.90);
            prod1.setMarca(nike);
            prod1.setCategoria(deportiva);
            prod1.setEstado(1);

            Producto prod2 = new Producto();
            prod2.setNombre("Adidas Samba OG");
            prod2.setDescripcion("Zapatillas clásicas de estilo urbano y cómodo.");
            prod2.setPrecio(399.90);
            prod2.setMarca(adidas);
            prod2.setCategoria(casual);
            prod2.setEstado(1);

            Producto prod3 = new Producto();
            prod3.setNombre("Puma Smash V2");
            prod3.setDescripcion("Zapatillas con diseño minimalista y suela duradera.");
            prod3.setPrecio(359.90);
            prod3.setMarca(puma);
            prod3.setCategoria(casual);
            prod3.setEstado(1);

            productoRepository.saveAll(List.of(prod1, prod2, prod3));

            // ✅ Crear tallas asociadas (ejemplo simple)
            for (Producto producto : List.of(prod1, prod2, prod3)) {
                List<Talla> tallas = List.of(
                        crearTalla(39, 5, producto),
                        crearTalla(40, 4, producto),
                        crearTalla(41, 3, producto));
                producto.setTallas(tallas);
                productoRepository.save(producto);
            }

            System.out.println("✅ Datos iniciales de categorías, marcas y productos cargados correctamente.");
        };
    }

    private Talla crearTalla(int numero, int stock, Producto producto) {
        Talla talla = new Talla();
        talla.setNumero(numero);
        talla.setStock(stock);
        talla.setProducto(producto);
        return talla;
    }
}
