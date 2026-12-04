package com.labajos.systembase_api.servicios;

import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import com.labajos.systembase_api.dto.EmpresaSolicitud;
import com.labajos.systembase_api.modelos.Empresa;
import com.labajos.systembase_api.repositorio.EmpresaRepositorio;

@Service
public class EmpresaServicio {

    private final EmpresaRepositorio repositorio;

    public EmpresaServicio(EmpresaRepositorio repositorio) {
        this.repositorio = repositorio;
    }

    public List<Empresa> listarTodas() {
        return repositorio.findAll();
    }

    public Empresa guardar(EmpresaSolicitud datos) {
        String nombreLimpio = datos.nombre().trim();
        String rucLimpio = datos.ruc().trim();

        if (repositorio.existsByRuc(rucLimpio)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Ya existe una empresa registrada con ese RUC");
        }

        if (repositorio.existsByNombreIgnoreCase(nombreLimpio)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Ya existe una empresa registrada con ese nombre");
        }

        Empresa empresa = new Empresa(null, nombreLimpio, rucLimpio);
        return repositorio.save(empresa);
    }
}