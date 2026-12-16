package com.example.power.model;

public class Socio {
    private String rut;
    private String nombreCompleto;
    private String telefono;


    public Socio(String rut, String nombreCompleto, String telefono) {
        setRut(rut);
        setNombreCompleto(nombreCompleto);
        setTelefono(telefono);
    }

    public String getRut() {
        return rut;
    }

    public void setRut(String rut) {
        if (rut == null || rut.trim().isEmpty())
            throw new IllegalArgumentException("EL RUT DEL SOCIO ES OBLIGATORIO");
        this.rut = rut.trim();
    }

    public String getNombreCompleto() {
        return nombreCompleto;
    }

    public void setNombreCompleto(String nombreCompleto) {
        if (nombreCompleto == null || nombreCompleto.trim().isEmpty())
            throw new IllegalArgumentException("EL NOMBRE DE SOCIO ES OBLIGATORIO");
        this.nombreCompleto = nombreCompleto.trim();
    }

    public String getTelefono() {
        return telefono;
    }

    public void setTelefono(String telefono) {
        if(telefono == null || telefono.trim().isEmpty())
            throw new IllegalArgumentException("EL TELEFONO DE SOCIO ES OBLIGATORIO");
        this.telefono = telefono.trim();
    }
}
