package com.labajos.systembase_api.servicios;

import java.util.ArrayList;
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
        validarDatosEquipo(datos, empresa);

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
        validarDatosEquipo(datos, empresa);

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

    private void validarDatosEquipo(EquipoSolicitud datos, Empresa empresa) {
        List<String> faltantes = new ArrayList<>();
        String tipo = datos.tipo().trim();
        boolean esAlmacenPropio = "00000000000".equals(empresa.getRuc());

        // 1. Validar tipo permitido
        boolean esComputo = tipo.equalsIgnoreCase("Laptop") || tipo.equalsIgnoreCase("Desktop");
        boolean esPeriferico = tipo.equalsIgnoreCase("Impresora")
                || tipo.equalsIgnoreCase("Escaner")
                || tipo.equalsIgnoreCase("Pistola");

        if (!esComputo && !esPeriferico) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "Tipo de equipo inválido. Usa: Laptop, Desktop, Impresora, Escaner o Pistola");
        }

        // 2. Validar fechas obligatorias cuando es cliente
        if (!esAlmacenPropio) {
            if (datos.fechaInicioAlquiler() == null) {
                faltantes.add("Fecha de Inicio de Alquiler");
            }
            if (datos.fechaFinAlquiler() == null) {
                faltantes.add("Fecha de Fin de Alquiler");
            }
        }

        // 3. Validar especificaciones según tipo
        if (esComputo) {
            if (esVacio(datos.procesador())) {
                faltantes.add("Procesador");
            }
            if (esVacio(datos.ram())) {
                faltantes.add("Memoria RAM");
            }
            if (esVacio(datos.disco())) {
                faltantes.add("Disco");
            }
            if (tipo.equalsIgnoreCase("Laptop") && esVacio(datos.tamano())) {
                faltantes.add("Tamaño de Pantalla");
            }
        } else {
            if (esVacio(datos.compatibilidad())) {
                faltantes.add("Compatibilidad");
            }
            if (esVacio(datos.interfaz())) {
                faltantes.add("Interfaz de Conexión");
            }
        }

        if (!faltantes.isEmpty()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "Faltan completar: " + String.join(", ", faltantes) + ".");
        }

        // 4. Validar coherencia de fechas
        if (!esAlmacenPropio && datos.fechaFinAlquiler().isBefore(datos.fechaInicioAlquiler())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "La fecha de fin de alquiler no puede ser anterior a la fecha de inicio");
        }
    }

    private void copiarDatos(EquipoSolicitud datos, Equipo equipo, Empresa empresa) {
        String tipo = datos.tipo().trim();
        equipo.setSerie(datos.serie().trim());
        equipo.setTipo(tipo);
        equipo.setModelo(datos.modelo().trim());
        equipo.setEmpresa(empresa);

        if (tipo.equalsIgnoreCase("Laptop") || tipo.equalsIgnoreCase("Desktop")) {
            equipo.setProcesador(limpiarTexto(datos.procesador()));
            equipo.setRam(limpiarTexto(datos.ram()));
            equipo.setDisco(limpiarTexto(datos.disco()));
            equipo.setTamano(tipo.equalsIgnoreCase("Laptop") ? limpiarTexto(datos.tamano()) : null);
            equipo.setCompatibilidad(null);
            equipo.setInterfaz(null);
        } else {
            equipo.setProcesador(null);
            equipo.setRam(null);
            equipo.setDisco(null);
            equipo.setTamano(null);
            equipo.setCompatibilidad(limpiarTexto(datos.compatibilidad()));
            equipo.setInterfaz(limpiarTexto(datos.interfaz()));
        }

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

    private boolean esVacio(String valor) {
        return valor == null || valor.isBlank();
    }

    private String limpiarTexto(String valor) {
        return (valor == null || valor.isBlank()) ? null : valor.trim();
    }
}