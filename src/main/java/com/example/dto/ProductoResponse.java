package com.example.dto;

import java.util.List;
import lombok.Data;

@Data
public class ProductoResponse {
    private int id;
    private String nombre;
    private String descripcion;
    private String marca;
    private String categoria;
    private double precio;
    private int estado;
    private List<TallaResponse> tallas;
}