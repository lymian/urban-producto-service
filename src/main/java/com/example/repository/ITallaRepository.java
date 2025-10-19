package com.example.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import com.example.model.Talla;

public interface ITallaRepository extends JpaRepository<Talla, Integer> {}