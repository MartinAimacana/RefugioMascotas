package modelo;

import java.util.ArrayList;
import java.util.List;

public class Evaluador extends Usuario {


    private int evaluacionesRealizadas;
    private int decisionesRegistradas;
    private int seguimientosRegistrados;
    private List<Evaluacion> evaluacionesAsignadas;

    public Evaluador(String usuario, String clave) {
        super(usuario, clave);

        this.evaluacionesRealizadas = 0;
        this.decisionesRegistradas = 0;
        this.seguimientosRegistrados = 0;
        this.evaluacionesAsignadas = new ArrayList<>();
    }



    public void sumarDecisionRegistrada() {
        decisionesRegistradas++;
    }

    public void sumarSeguimientoRegistrado() {
        seguimientosRegistrados++;
    }

    public void registrarEvaluacionRealizada(Evaluacion ev) {
        evaluacionesRealizadas++;
        evaluacionesAsignadas.add(ev);
    }



    public int getEvaluacionesRealizadas() {
        return evaluacionesRealizadas;
    }

    public int getDecisionesRegistradas() {
        return decisionesRegistradas;
    }

    public int getSeguimientosRegistrados() {
        return seguimientosRegistrados;
    }

    public List<Evaluacion> getEvaluacionesAsignadas() {
        return evaluacionesAsignadas;
    }



    @Override
    public Rol getRolEnum() {
        return Rol.EVALUADOR;
    }

    @Override
    public String getRol() {
        return "Evaluador";
    }

    @Override
    public String toString() {
        return super.toString();
    }
}
