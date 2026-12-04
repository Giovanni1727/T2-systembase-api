package com.labajos.systembase_api.dto;

public record LoginRespuesta(
    String token,
    String rol,
    Long empresaId,
    String empresaNombre
) {}