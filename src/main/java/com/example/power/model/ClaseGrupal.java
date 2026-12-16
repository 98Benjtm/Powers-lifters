package com.example.power.model;

public class ClaseGrupal extends  ServicioContratado implements Reprogramable{
    private int cupo;
    private String disciplina;

    public ClaseGrupal(String codigo, String nombreServicio, int duracionSemanas, String horarioPreferente, Socio socio, int cupo, String disciplina) {
        super(codigo, nombreServicio, duracionSemanas, horarioPreferente, socio);
        setCupo(cupo);
        setDisciplina(disciplina);
    }


    @Override
    public int calcularCosto() {
        int costo = 4000 * getDuracionSemanas();
        if (disciplina.equalsIgnoreCase("Spinning"));{
            costo += 6000;
        }
        return costo;
    }

    @Override
    public void reprogramar(String NuevoHorario){
        setHorarioPreferente(NuevoHorario);
    }
    @Override
    public String getTipo() {
        return "ClaseGrupal";
    }

    public int getCupo() {
        return cupo;
    }

    public void setCupo(int cupo) {
        if (cupo < 5 || cupo > 30 ){
            throw new IllegalArgumentException("EL CUPO DEBE ESTAR ENTRE 5 Y 30 PERSONAS ");

        }
        this.cupo = cupo;
    }

    public String getDisciplina() {
        return disciplina;
    }

    public void setDisciplina(String disciplina) {
        if (disciplina == null ||
                (!disciplina.equalsIgnoreCase("Spinning") &&
                        !disciplina.equalsIgnoreCase("Yoga") &&
                        !disciplina.equalsIgnoreCase("Funcional"))) {
            throw new IllegalArgumentException("La disciplina debe ser Spinning, Yoga o Funcional.");
        }
        this.disciplina = disciplina;
    }
}
