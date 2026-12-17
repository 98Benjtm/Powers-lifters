package com.example.power.repository;

import com.example.power.dao.ServicioDAO;
import com.example.power.dao.SocioDAO;
import com.example.power.dao.SocioDAOMySql;
import com.example.power.model.Reprogramable;
import com.example.power.model.ServicioContratado;
import com.example.power.model.Socio;
import java.sql.SQLException;
import java.util.List;

public class ServicioRepository {
    private final ServicioDAO servicioDAO;
    private final SocioDAO socioDAO;

    public ServicioRepository(ServicioDAO servicioDAO, SocioDAOMySql socioDAO) {
        this.servicioDAO = servicioDAO;
        this.socioDAO = socioDAO;
    }

    public boolean registrarServicio(ServicioContratado servicio) throws SQLException {
        if (servicioDAO.buscarPorCodigo(servicio.getCodigo()) != null) {
            throw new IllegalArgumentException("Ya existe un servicio con el código " + servicio.getCodigo());
        }

        if (socioDAO.buscarPorRut(servicio.getSocio().getRut()) == null) {
            socioDAO.guardar(servicio.getSocio());
        }

        return servicioDAO.guardar(servicio);
    }

    public List<ServicioContratado> listarServicios() {
        return servicioDAO.listarTodos();
    }

    public ServicioContratado buscarServicioPorCodigo(String codigo) {
        return servicioDAO.buscarPorCodigo(codigo);
    }

    public boolean actualizarServicio(ServicioContratado servicio) throws SQLException {
        if (socioDAO.buscarPorRut(servicio.getSocio().getRut()) == null) {
            socioDAO.guardar(servicio.getSocio());
        } else {
            socioDAO.actualizar(servicio.getSocio());
        }
        return servicioDAO.actualizar(servicio);
    }

    public boolean eliminarServicio(String codigo) {
        return servicioDAO.eliminar(codigo);
    }

    public boolean reprogramarServicio(String codigo, String nuevoHorario) {
        ServicioContratado servicio = servicioDAO.buscarPorCodigo(codigo);
        if (servicio == null) {
            throw new IllegalArgumentException("No se encontró el servicio " + codigo);
        }
        if (!(servicio instanceof Reprogramable)) {
            throw new IllegalArgumentException("Este tipo de servicio no se puede reprogramar.");
        }
        ((Reprogramable) servicio).reprogramar(nuevoHorario);
        return servicioDAO.actualizar(servicio);
    }

    public boolean aplicaDescuento(ServicioContratado servicio, List<ServicioContratado> todosLosServicios) {
        String rutSocio = servicio.getSocio().getRut();
        long cantidadServicios = todosLosServicios.stream()
                .filter(s -> s.getSocio().getRut().equalsIgnoreCase(rutSocio))
                .count();
        return cantidadServicios >= 3;
    }

    public int calcularCostoFinal(ServicioContratado servicio, List<ServicioContratado> todosLosServicios) {
        int costoBase = servicio.calcularCosto();
        if (aplicaDescuento(servicio, todosLosServicios)) {
            return (int) Math.round(costoBase * 0.90);
        }
        return costoBase;
    }

    public List<Socio> listarSocios() throws SQLException {
        return socioDAO.listarTodos();
    }

    public Socio buscarSocioPorRut(String rut) throws SQLException {
        return socioDAO.buscarPorRut(rut);
    }
}