package modelo;

import java.io.Serializable;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;


public class Solicitud implements Serializable {
    private static final long serialVersionUID = 1L;
    private static final DateTimeFormatter FMT = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    public enum Preferencia {
        PRINCIPAL("Opción principal"),
        SECUNDARIA("Opción secundaria");

        private final String etiqueta;
        Preferencia(String etiqueta) { this.etiqueta = etiqueta; }
        public String getEtiqueta()   { return etiqueta; }
    }

    private Postulante postulante;
    private Perro perro;
    private Preferencia preferencia;
    private LocalDate fecha;

    public Solicitud(Postulante postulante, Perro perro, Preferencia preferencia) {
        this.postulante  = postulante;
        this.perro       = perro;
        this.preferencia = preferencia;
        this.fecha       = LocalDate.now();
    }

    public Postulante getPostulante() { return postulante; }
    public Perro getPerro()           { return perro; }
    public Preferencia getPreferencia() { return preferencia; }
    public void setPreferencia(Preferencia preferencia) { this.preferencia = preferencia; }
    public LocalDate getFecha()       { return fecha; }

    @Override
    public String toString() {
        return "Solicitud: " + postulante.getNombre() +
               " → " + perro.getNombre() +
               " [" + preferencia.getEtiqueta() + "]" +
               " | Fecha: " + fecha.format(FMT);
    }
}
