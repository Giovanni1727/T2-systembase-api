package com.labajos.systembase_api.controlador;

import java.net.URI;
import java.util.List;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import jakarta.validation.Valid;

import com.labajos.systembase_api.dto.EquipoSolicitud;
import com.labajos.systembase_api.modelos.Equipo;
import com.labajos.systembase_api.servicios.EquipoServicio;

@RestController
@RequestMapping("/api/equipos")
@CrossOrigin(origins = "http://localhost:4200")
public class EquipoControlador {

    private final EquipoServicio servicio;

    public EquipoControlador(EquipoServicio servicio) {
        this.servicio = servicio;
    }

    @GetMapping
    public List<Equipo> listarTodos() {
        return servicio.listarTodos();
    }

    @GetMapping("/empresa/{empresaId}")
    public List<Equipo> listarPorEmpresa(@PathVariable("empresaId") Long empresaId) {
        return servicio.listarPorEmpresa(empresaId);
    }

    @PostMapping
    public ResponseEntity<Equipo> registrar(@Valid @RequestBody EquipoSolicitud equipo) {
        Equipo creado = servicio.crear(equipo);
        URI ubicacion = URI.create("/api/equipos/" + creado.getId());
        return ResponseEntity.created(ubicacion).body(creado);
    }

    @PutMapping("/{id}")
    public Equipo actualizar(@PathVariable("id") Long id, @Valid @RequestBody EquipoSolicitud equipoActualizado) {
        return servicio.actualizar(id, equipoActualizado);
    }

    @DeleteMapping("/serie/{serie}")
    public ResponseEntity<Void> eliminarPorSerie(@PathVariable("serie") String serie) {
        servicio.eliminarPorSerie(serie);
        return ResponseEntity.noContent().build();
    }
}