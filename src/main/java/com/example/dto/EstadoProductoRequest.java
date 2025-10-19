package com.example.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class EstadoProductoRequest {

    @NotNull(message = "El estado es obligatorio")
    @Min(value = 0, message = "Estado mínimo permitido es 0")
    @Max(value = 1, message = "Estado máximo permitido es 1")
    private Integer estado;
}
