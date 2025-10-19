package com.example.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import com.example.model.Categoria;

public interface ICategoriaRepository extends JpaRepository<Categoria, Integer> {}