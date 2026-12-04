package com.labajos.systembase_api.servicios;

import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import com.labajos.systembase_api.dto.UsuarioRespuesta;
import com.labajos.systembase_api.dto.UsuarioSolicitud;
import com.labajos.systembase_api.modelos.Empresa;
import com.labajos.systembase_api.modelos.Usuario;
import com.labajos.systembase_api.repositorio.EmpresaRepositorio;
import com.labajos.systembase_api.repositorio.UsuarioRepositorio;

@Service
public class AuthServicio {

    private final UsuarioRepositorio usuarioRepositorio;
    private final EmpresaRepositorio empresaRepositorio;

    public AuthServicio(UsuarioRepositorio usuarioRepositorio, EmpresaRepositorio empresaRepositorio) {
        this.usuarioRepositorio = usuarioRepositorio;
        this.empresaRepositorio = empresaRepositorio;
    }

    public Usuario autenticar(String correo, String password) {
        Usuario usuario = usuarioRepositorio.findByCorreo(correo.trim());
        if (usuario != null && usuario.getPassword().equals(password)) {
            return usuario;
        }
        throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Credenciales incorrectas");
    }

    public UsuarioRespuesta guardarUsuario(UsuarioSolicitud datos) {
        String correoLimpio = datos.correo().trim();

        if (usuarioRepositorio.existsByCorreoIgnoreCase(correoLimpio)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Ya existe un usuario con ese correo");
        }

        Empresa empresa = empresaRepositorio.findById(datos.empresa().id())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "La empresa seleccionada no existe"));

        String rolFinal = (datos.rol() == null || datos.rol().isBlank())
                ? "CLIENTE"
                : datos.rol().trim().toUpperCase();

        if (!rolFinal.equals("ADMIN") && !rolFinal.equals("CLIENTE")) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "El rol debe ser ADMIN o CLIENTE");
        }

        Usuario nuevo = new Usuario(null, correoLimpio, datos.password(), rolFinal, empresa);
        return UsuarioRespuesta.de(usuarioRepositorio.save(nuevo));
    }

    public List<UsuarioRespuesta> listarUsuarios() {
        return usuarioRepositorio.findAll().stream()
                .map(UsuarioRespuesta::de)
                .toList();
    }
}