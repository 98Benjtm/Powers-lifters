package com.example.power.dao;

import com.example.power.model.ServicioContratado;
import java.util.List;

public interface ServicioDAO {
    boolean guardar(ServicioContratado servicio);
    List<ServicioContratado> listarTodos();
    ServicioContratado buscarPorCodigo(String codigo);
    boolean actualizar(ServicioContratado servicio);
    boolean eliminar(String codigo);
}
