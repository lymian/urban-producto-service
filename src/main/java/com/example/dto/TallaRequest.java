package com.example.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class TallaRequest {

    @NotNull(message = "El número de talla es obligatorio")
    @Min(value = 1, message = "El número de talla debe ser mayor que 0")
    private Integer numero;

    @NotNull(message = "El stock es obligatorio")
    @Min(value = 0, message = "El stock no puede ser negativo")
    private Integer stock;
}
