package negocio;

import java.io.Serializable;
import java.util.ArrayList;
import modelo.*;

public class Sistema implements Serializable {
    private static final long serialVersionUID = 1L;

    private ArrayList<Usuario>       usuarios;
    private ArrayList<Perro>         perros;
    private ArrayList<Postulante>    postulantes;
    private ArrayList<Evaluacion>    evaluaciones;
    private ArrayList<Seguimiento>   seguimientos;
    private ArrayList<Solicitud>     solicitudes;
    private int contadorPerros;
    private int contadorEvaluaciones;
    private int contadorSeguimientos;

    public Sistema() {
        usuarios       = new ArrayList<>();
        perros         = new ArrayList<>();
        postulantes    = new ArrayList<>();
        evaluaciones   = new ArrayList<>();
        seguimientos   = new ArrayList<>();
        solicitudes    = new ArrayList<>();
        contadorPerros        = 1;
        contadorEvaluaciones  = 1;
        contadorSeguimientos  = 1;
    }

    public ArrayList<Usuario>         getUsuarios()    { return usuarios; }
    public ArrayList<Perro>           getPerros()      { return perros; }
    public ArrayList<Postulante>      getPostulantes() { return postulantes; }
    public ArrayList<Evaluacion>      getEvaluaciones(){ return evaluaciones; }
    public ArrayList<Seguimiento>     getSeguimientos(){ return seguimientos; }
    public ArrayList<Solicitud>       getSolicitudes() { return solicitudes; }

    public int generarCodigoPerro()       { return contadorPerros++; }
    public int generarCodigoEvaluacion()  { return contadorEvaluaciones++; }
    public int generarCodigoSeguimiento() { return contadorSeguimientos++; }
}
