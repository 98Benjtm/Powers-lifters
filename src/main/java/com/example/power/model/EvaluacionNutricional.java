package com.example.power.model;

import java.util.Set;

public class EvaluacionNutricional extends ServicioContratado{
    private int cantidadControles;
    private String tipoPlan;

    public EvaluacionNutricional(String codigo, String nombreServicio, int duracionSemanas, String horarioPreferente, Socio socio, int cantidadControles, String tipoPlan) {
        super(codigo, nombreServicio, duracionSemanas, horarioPreferente, socio);
        if (!codigo.startsWith("EN-")) {
            throw new IllegalArgumentException("UNA EVALUACION NUTRICIONAL DEBE TENER UN PREFIJO DE EN-.");
        }
        setCantidadControles(cantidadControles);
        setTipoPlan(tipoPlan);
    }

    @Override
    public int calcularCosto() {
        int costo = 25000 + (12000 * cantidadControles);
        if(tipoPlan.equals("DEPOTISTA")){
            costo += 10000;
        }
        return costo;
    }


    @Override
    public String getTipo() {
        return "EVALUACION NUTRICIONAL";
    }

    public int getCantidadControles() {
        return cantidadControles;
    }

    public void setCantidadControles(int cantidadControles) {
        if (cantidadControles < 1 || cantidadControles > 6) {
            throw new IllegalArgumentException("LA CANTIDAD DE CONTROLES DEBE ESTAR ENTRE 1 Y 6.");
        }
        this.cantidadControles = cantidadControles;
    }

    public String getTipoPlan() {
        return tipoPlan;
    }

    public void setTipoPlan(String tipoPlan) {
        if (tipoPlan == null ||
                (!tipoPlan.equalsIgnoreCase("Deportivo") &&
                        !tipoPlan.equalsIgnoreCase("Reducción de peso") &&
                        !tipoPlan.equalsIgnoreCase("Mantención"))) {
            throw new IllegalArgumentException("EL TIPO DE PLAN DEBE SER DEPOORTIVO, REDUCCION DE PESO O MANTENCION.");
        }
        this.tipoPlan = tipoPlan;
    }
}
