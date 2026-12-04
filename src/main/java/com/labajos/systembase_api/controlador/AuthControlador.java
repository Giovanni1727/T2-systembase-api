package com.labajos.systembase_api.controlador;

import java.net.URI;
import java.util.List;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import jakarta.validation.Valid;

import com.labajos.systembase_api.dto.LoginRespuesta;
import com.labajos.systembase_api.dto.LoginSolicitud;
import com.labajos.systembase_api.dto.UsuarioRespuesta;
import com.labajos.systembase_api.dto.UsuarioSolicitud;
import com.labajos.systembase_api.modelos.Usuario;
import com.labajos.systembase_api.seguridad.SesionFalsa;
import com.labajos.systembase_api.servicios.AuthServicio;

@RestController
@RequestMapping("/api/auth")
@CrossOrigin(origins = "http://localhost:4200")
public class AuthControlador {

    private final AuthServicio authServicio;
    private final SesionFalsa sesionFalsa;

    public AuthControlador(AuthServicio authServicio, SesionFalsa sesionFalsa) {
        this.authServicio = authServicio;
        this.sesionFalsa = sesionFalsa;
    }

    @PostMapping("/login")
    public LoginRespuesta login(@Valid @RequestBody LoginSolicitud peticion) {
        Usuario usuario = authServicio.autenticar(peticion.correo(), peticion.password());
        String token = sesionFalsa.crearToken(usuario);
        String empresaNombre = usuario.getEmpresa() != null ? usuario.getEmpresa().getNombre() : "";

        return new LoginRespuesta(token, usuario.getRol(), usuario.getEmpresa().getId(), empresaNombre);
    }

    @PostMapping("/registro")
    public ResponseEntity<UsuarioRespuesta> registrarUsuario(@Valid @RequestBody UsuarioSolicitud nuevoUsuario) {
        UsuarioRespuesta creado = authServicio.guardarUsuario(nuevoUsuario);
        URI ubicacion = URI.create("/api/auth/usuarios/" + creado.id());
        return ResponseEntity.created(ubicacion).body(creado);
    }

    @GetMapping("/usuarios")
    public List<UsuarioRespuesta> listarUsuarios() {
        return authServicio.listarUsuarios();
    }
}