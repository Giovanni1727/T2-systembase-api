package com.labajos.systembase_api.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

@JsonIgnoreProperties(ignoreUnknown = true)
public record UsuarioSolicitud(
    @NotBlank(message = "El correo es obligatorio")
    @Size(max = 100, message = "El correo admite como máximo 100 caracteres")
    String correo,

    @NotBlank(message = "La contraseña es obligatoria")
    @Size(min = 4, max = 100, message = "La contraseña debe tener entre 4 y 100 caracteres")
    String password,

    @Size(max = 20, message = "El rol admite como máximo 20 caracteres")
    String rol,

    @NotNull(message = "La empresa es obligatoria")
    @Valid
    EmpresaRef empresa
) {}