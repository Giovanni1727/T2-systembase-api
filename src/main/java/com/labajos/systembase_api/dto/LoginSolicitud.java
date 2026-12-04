package com.labajos.systembase_api.dto;

import jakarta.validation.constraints.NotBlank;

public record LoginSolicitud(
    @NotBlank(message = "El correo o usuario es obligatorio")
    String correo,

    @NotBlank(message = "La contraseña es obligatoria")
    String password
) {}