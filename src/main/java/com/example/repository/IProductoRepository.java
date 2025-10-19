package com.example.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import com.example.model.Producto;
import java.util.List;

public interface IProductoRepository extends JpaRepository<Producto, Integer> {
    List<Producto> findByMarca_Nombre(String marca);

    List<Producto> findByEstado(int estado);

    List<Producto> findByCategoriaId(int categoriaId);
}