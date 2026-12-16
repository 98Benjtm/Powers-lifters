package com.example.power.model;

public class EntrenamientoPersonal extends ServicioContratado implements Reprogramable {
    private int sesionPorSemana;
    private String nivel;

    public EntrenamientoPersonal(String codigo, String nombreServicio, int duracionSemanas, String horarioPreferente, Socio socio, int sesionPorSemana, String nivel) {
        super(codigo, nombreServicio, duracionSemanas, horarioPreferente, socio);
        if (!codigo.startsWith("EP-")){
            throw new IllegalArgumentException("UN ENTRENAMIENTO PERSONAL DEBE TENER CODIGO EP-");
        }
        setSesionPorSemana(sesionPorSemana);
        setNivel(nivel);
    }

    @Override
    public int calcularCosto() {
        int costo = 6000 * sesionPorSemana * getDuracionSemanas();
        if(nivel.equals("AVANZADO")){
            costo += 15000;
        }
        return costo;
    }

    @Override
    public void reprogramar(String NuevoHorario){
        setHorarioPreferente(NuevoHorario);
    }
    @Override
    public String getTipo() {
        return "ENTRENAMIENTO PERSONAL";
    }

    public int getSesionPorSemana() {
        return sesionPorSemana;
    }

    public void setSesionPorSemana(int sesionPorSemana) {
        if (sesionPorSemana < 1 || sesionPorSemana > 5) {
            throw new IllegalArgumentException("Las sesiones por semana deben estar entre 1 y 5.");
        }
        this.sesionPorSemana = sesionPorSemana;
    }


    public String getNivel() {
        return nivel;
    }

    public void setNivel(String nivel) {
        if (nivel == null ||
                (!nivel.equalsIgnoreCase("Principiante") &&
                        !nivel.equalsIgnoreCase("Intermedio") &&
                        !nivel.equalsIgnoreCase("Avanzado"))) {
            throw new IllegalArgumentException("EL NIVEL DEBE SER PRINCIPIANTE, INTERMEDIO O AVANZADO");
        }
        this.nivel = nivel;
    }
}
