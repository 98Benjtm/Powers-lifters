package com.example.power.dao;

import com.example.power.model.Socio;
import java.util.List;

public interface SocioDAO {
    boolean guardar(Socio socio);
    Socio buscarPorRut(String rut);
    List<Socio> listarTodos();
    boolean actualizar(Socio socio);
    boolean eliminar(String rut);
}