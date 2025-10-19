package com.example.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import com.example.model.Marca;

public interface IMarcaRepository extends JpaRepository<Marca, Integer> {}