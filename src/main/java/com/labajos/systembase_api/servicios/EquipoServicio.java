package com.labajos.systembase_api.servicios;

import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import com.labajos.systembase_api.dto.EquipoSolicitud;
import com.labajos.systembase_api.modelos.Empresa;
import com.labajos.systembase_api.modelos.Equipo;
import com.labajos.systembase_api.repositorio.EmpresaRepositorio;
import com.labajos.systembase_api.repositorio.EquipoRepositorio;

@Service
public class EquipoServicio {

    private final EquipoRepositorio repositorio;
    private final EmpresaRepositorio empresaRepositorio;

    public EquipoServicio(EquipoRepositorio repositorio, EmpresaRepositorio empresaRepositorio) {
        this.repositorio = repositorio;
        this.empresaRepositorio = empresaRepositorio;
    }

    public List<Equipo> listarTodos() {
        return repositorio.findAll();
    }

    public List<Equipo> listarPorEmpresa(Long empresaId) {
        if (!empresaRepositorio.existsById(empresaId)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "La empresa solicitada no existe");
        }
        return repositorio.findByEmpresaId(empresaId);
    }

    public Equipo crear(EquipoSolicitud datos) {
        String serieLimpia = datos.serie().trim();

        if (repositorio.existsBySerieIgnoreCase(serieLimpia)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Ya existe un equipo con esa serie");
        }

        Empresa empresa = buscarEmpresa(datos.empresa().id());
        validarFechasAlquiler(datos, empresa);

        Equipo equipo = new Equipo();
        copiarDatos(datos, equipo, empresa);
        return repositorio.save(equipo);
    }

    public Equipo actualizar(Long id, EquipoSolicitud datos) {
        Equipo equipo = repositorio.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "No existe un equipo con ese ID"));

        String serieLimpia = datos.serie().trim();
        if (repositorio.existsBySerieIgnoreCaseAndIdNot(serieLimpia, id)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Ya existe otro equipo con esa serie");
        }

        Empresa empresa = buscarEmpresa(datos.empresa().id());
        validarFechasAlquiler(datos, empresa);

        copiarDatos(datos, equipo, empresa);
        return repositorio.save(equipo);
    }

    public void eliminarPorSerie(String serie) {
        Equipo equipo = repositorio.findBySerie(serie.trim())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "No existe un equipo con esa serie"));
        repositorio.delete(equipo);
    }

    private Empresa buscarEmpresa(Long empresaId) {
        return empresaRepositorio.findById(empresaId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "La empresa seleccionada no existe"));
    }

    private void validarFechasAlquiler(EquipoSolicitud datos, Empresa empresa) {
        boolean esAlmacenPropio = "00000000000".equals(empresa.getRuc());
        if (esAlmacenPropio) {
            return;
        }

        if (datos.fechaInicioAlquiler() != null && datos.fechaFinAlquiler() != null
                && datos.fechaFinAlquiler().isBefore(datos.fechaInicioAlquiler())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "La fecha de fin de alquiler no puede ser anterior a la fecha de inicio");
        }
    }

    private void copiarDatos(EquipoSolicitud datos, Equipo equipo, Empresa empresa) {
        equipo.setSerie(datos.serie().trim());
        equipo.setTipo(datos.tipo().trim());
        equipo.setModelo(datos.modelo().trim());
        equipo.setEmpresa(empresa);
        equipo.setProcesador(limpiarTexto(datos.procesador()));
        equipo.setRam(limpiarTexto(datos.ram()));
        equipo.setDisco(limpiarTexto(datos.disco()));
        equipo.setTamano(limpiarTexto(datos.tamano()));
        equipo.setCompatibilidad(limpiarTexto(datos.compatibilidad()));
        equipo.setInterfaz(limpiarTexto(datos.interfaz()));

        boolean esAlmacenPropio = "00000000000".equals(empresa.getRuc());
        if (esAlmacenPropio) {
            equipo.setFechaInicioAlquiler(null);
            equipo.setFechaFinAlquiler(null);
            equipo.setMesesAlquiler(null);
        } else {
            equipo.setFechaInicioAlquiler(datos.fechaInicioAlquiler());
            equipo.setFechaFinAlquiler(datos.fechaFinAlquiler());
            equipo.setMesesAlquiler(datos.mesesAlquiler());
        }
    }

    private String limpiarTexto(String valor) {
        return (valor == null || valor.isBlank()) ? null : valor.trim();
    }
}