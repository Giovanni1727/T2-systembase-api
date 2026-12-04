package com.labajos.systembase_api.dto;

import java.time.LocalDate;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

@JsonIgnoreProperties(ignoreUnknown = true)
public record EquipoSolicitud(
    @NotBlank(message = "El número de serie es obligatorio")
    @Size(max = 30, message = "La serie admite como máximo 30 caracteres")
    String serie,

    @NotBlank(message = "El tipo de equipo es obligatorio")
    @Size(max = 30, message = "El tipo admite como máximo 30 caracteres")
    String tipo,

    @NotBlank(message = "El modelo es obligatorio")
    @Size(max = 100, message = "El modelo admite como máximo 100 caracteres")
    String modelo,

    @NotNull(message = "La empresa propietaria es obligatoria")
    @Valid
    EmpresaRef empresa,

    @Size(max = 30, message = "El procesador admite como máximo 30 caracteres")
    String procesador,

    @Size(max = 30, message = "La RAM admite como máximo 30 caracteres")
    String ram,

    @Size(max = 30, message = "El disco admite como máximo 30 caracteres")
    String disco,

    @Size(max = 30, message = "El tamaño admite como máximo 30 caracteres")
    String tamano,

    @Size(max = 30, message = "La compatibilidad admite como máximo 30 caracteres")
    String compatibilidad,

    @Size(max = 30, message = "La interfaz admite como máximo 30 caracteres")
    String interfaz,

    LocalDate fechaInicioAlquiler,

    LocalDate fechaFinAlquiler,

    @Min(value = 1, message = "Los meses de alquiler deben ser al menos 1")
    Integer mesesAlquiler
) {}