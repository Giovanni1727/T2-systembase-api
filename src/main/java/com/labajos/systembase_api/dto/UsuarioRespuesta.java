package com.labajos.systembase_api.dto;

import com.labajos.systembase_api.modelos.Empresa;
import com.labajos.systembase_api.modelos.Usuario;

public record UsuarioRespuesta(
    Long id,
    String correo,
    String rol,
    Empresa empresa
) {
    public static UsuarioRespuesta de(Usuario usuario) {
        return new UsuarioRespuesta(
            usuario.getId(),
            usuario.getCorreo(),
            usuario.getRol(),
            usuario.getEmpresa()
        );
    }
}