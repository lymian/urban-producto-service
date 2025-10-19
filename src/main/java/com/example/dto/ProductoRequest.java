package com.example.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import java.util.List;
import lombok.Data;

@Data
public class ProductoRequest {

    @NotBlank(message = "El nombre del producto es obligatorio")
    @Size(max = 100, message = "El nombre no debe superar los 100 caracteres")
    private String nombre;

    @NotBlank(message = "La descripción es obligatoria")
    @Size(max = 500, message = "La descripción no debe superar los 500 caracteres")
    private String descripcion;

    @NotNull(message = "El precio es obligatorio")
    @Positive(message = "El precio debe ser mayor que 0")
    private Double precio;

    @NotNull(message = "Debe indicar una marca válida")
    @Positive(message = "El ID de marca debe ser mayor que 0")
    private Integer marcaId;

    @NotNull(message = "Debe indicar una categoría válida")
    @Positive(message = "El ID de categoría debe ser mayor que 0")
    private Integer categoriaId;

    @NotNull(message = "Debe incluir una lista de tallas")
    @Size(min = 1, message = "Debe registrar al menos una talla para el producto")
    @Valid
    private List<TallaRequest> tallas;
}
