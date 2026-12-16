package com.example.power.model;

import javafx.css.Match;

public abstract class ServicioContratado {
    public final String codigo;
    private String nombreServicio;
    private int duracionSemanas;
    private String horarioPreferente;
    private String estado;
    private Socio socio;

    public ServicioContratado(String codigo, String nombreServicio, int duracionSemanas,
                              String horarioPreferente, Socio socio) {
        if (codigo == null || !codigo.matches("(CG|EP|EN)-\\d{4}")) {
            throw new IllegalArgumentException("El código debe tener formato CG-0000, EP-0000 o EN-0000.");
        }
        this.codigo = codigo;
        setNombreServicio(nombreServicio);
        setDuracionSemanas(duracionSemanas);
        setHorarioPreferente(horarioPreferente);
        setSocio(socio);
        this.estado = "Solicitado";
    }
    public abstract int calcularCosto();

    public int calcularCosto(double porcentajeDescuento){
        if (porcentajeDescuento < 0 || porcentajeDescuento > 100) {
            throw new IllegalArgumentException("Porcentaje descuento deve ser entre 0 e 100.");
        }
        return (int) Math.round(calcularCosto() * (1 - porcentajeDescuento / 100.0));
    }


    public  abstract  String getTipo();



    public String getCodigo() {
        return codigo;
    }

    public String getNombreServicio() {
        return nombreServicio;
    }

    public void setNombreServicio(String nombreServicio) {
        this.nombreServicio = nombreServicio;
    }

    public int getDuracionSemanas() {
        return duracionSemanas;
    }

    public void setDuracionSemanas(int duracionSemanas) {
        this.duracionSemanas = duracionSemanas;
    }

    public String getHorarioPreferente() {
        return horarioPreferente;
    }

    public void setHorarioPreferente(String horarioPreferente) {
        this.horarioPreferente = horarioPreferente;
    }

    public String getEstado() {
        return estado;
    }

    public void setEstado(String estado) {
        this.estado = estado;
    }

    public Socio getSocio() {
        return socio;
    }

    public void setSocio(Socio socio) {
        this.socio = socio;
    }
}

