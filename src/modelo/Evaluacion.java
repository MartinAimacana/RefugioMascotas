package modelo;

import java.io.Serializable;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import estructuras.ListaEnlazada;

public class Evaluacion implements Serializable {
    private static final long serialVersionUID = 1L;
    private static final DateTimeFormatter FMT = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    private int        codigo;
    private Perro      perro;
    private Postulante postulante;
    private Evaluador  evaluador;
    private int        puntaje;
    private String     resultado;
    private String     recomendacion;
    private String     decision;
    private String     motivoDecision;
    private LocalDate  fechaCreacion;
    private LocalDate  fechaDecision;
    private ListaEnlazada<String> historialMovimientos;

    public Evaluacion(int codigo, Perro perro, Postulante postulante,
                      Evaluador evaluador, int puntaje,
                      String resultado, String recomendacion) {
        this.codigo       = codigo;
        this.perro        = perro;
        this.postulante   = postulante;
        this.evaluador    = evaluador;
        this.puntaje      = puntaje;
        this.resultado    = resultado;
        this.recomendacion = recomendacion;
        this.decision     = "Pendiente";
        this.motivoDecision = "";
        this.fechaCreacion = LocalDate.now();
        this.fechaDecision = null;
        this.historialMovimientos = new ListaEnlazada<>();
        registrarMovimiento("Evaluacion creada por " + evaluador.getUsuario() +
                            ". Puntaje: " + puntaje + "/100, resultado: " + resultado + ".");
    }

    public void registrarMovimiento(String desc) {
        historialMovimientos.agregar(LocalDate.now().format(FMT) + " - " + desc);
    }

    public int contarMovimientosRecursivo() {
        return historialMovimientos.contarRecursivo();
    }

    public void aplicarDecision(String decision, String motivo) {
        this.decision       = decision;
        this.motivoDecision = motivo;
        this.fechaDecision  = LocalDate.now();
        String det = motivo.isEmpty() ? "" : " Motivo: " + motivo;
        registrarMovimiento("Decision: " + decision + "." + det);
    }

    
    public int        getCodigo()            { return codigo; }
    public Perro      getPerro()             { return perro; }
    public Postulante getPostulante()        { return postulante; }
    public Evaluador  getEvaluador()         { return evaluador; }
    public int        getPuntaje()           { return puntaje; }
    public String     getResultado()         { return resultado; }
    public String     getRecomendacion()     { return recomendacion; }
    public String     getDecision()          { return decision; }
    public String     getMotivoDecision()    { return motivoDecision; }
    public LocalDate  getFechaCreacion()     { return fechaCreacion; }
    public LocalDate  getFechaDecision()     { return fechaDecision; }
    public ListaEnlazada<String> getHistorialMovimientos() { return historialMovimientos; }

    @Override
    public String toString() {
        String fd = fechaDecision == null ? "-" : fechaDecision.format(FMT);
        return "Evaluacion #" + codigo +
               " | " + fechaCreacion.format(FMT) +
               " | Perro: " + perro.getNombre() +
               " | Postulante: " + postulante.getNombre() +
               " | Evaluador: " + evaluador.getUsuario() +
               " | Puntaje: " + puntaje + "/100" +
               " | Resultado: " + resultado +
               " | Decision: " + decision +
               " | Fecha dec: " + fd +
               (motivoDecision.isEmpty() ? "" : " | Motivo: " + motivoDecision) +
               "\n  Recomendacion: " + recomendacion;
    }
}
