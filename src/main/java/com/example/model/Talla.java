package com.example.model;

import jakarta.persistence.*;
import lombok.Data;

@Entity
@Table(name = "tallas")
@Data
public class Talla {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int id;

    @Column(name = "numero_talla")
    private int numero;

    private int stock;

    @ManyToOne
    @JoinColumn(name = "producto_id")
    private Producto producto;
}