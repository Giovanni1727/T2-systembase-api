package com.labajos.systembase_api.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

@JsonIgnoreProperties(ignoreUnknown = true)
public record EmpresaRef(
    @NotNull(message = "La empresa es obligatoria")
    @Min(value = 1, message = "Debe seleccionar una empresa válida")
    Long id
) {}