package modelo;

import java.io.Serializable;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

public class Seguimiento implements Serializable {
    private static final long serialVersionUID = 1L;
    private static final DateTimeFormatter FORMATO_FECHA = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    private int codigo;
    private Evaluacion evaluacion;
    private String descripcion;
    private String estado;
    private LocalDate fecha;
    private LocalDate fechaProgramada;

    public Seguimiento(int codigo, Evaluacion evaluacion, String descripcion, String estado) {
        this.codigo = codigo;
        this.evaluacion = evaluacion;
        this.descripcion = descripcion;
        this.estado = estado;
        this.fecha = LocalDate.now();
        this.fechaProgramada = LocalDate.now();
    }

    public int getCodigo() {
        return codigo;
    }

    public Evaluacion getEvaluacion() {
        return evaluacion;
    }

    public String getDescripcion() {
        return descripcion;
    }

    public String getEstado() {
        return estado;
    }

    public LocalDate getFecha() {
        return fecha;
    }
    public LocalDate getFechaProgramada() {
        return fechaProgramada != null ? fechaProgramada : fecha;
    }
    public void setDescripcion(String descripcion) { this.descripcion = descripcion; }
    public void setEstado(String estado) { this.estado = estado; }
    public void setFecha(LocalDate fecha) { this.fecha = fecha; }
    public void setFechaProgramada(LocalDate fechaProgramada) { this.fechaProgramada = fechaProgramada; }

    @Override
    public String toString() {
        return "Seguimiento: " + codigo +
                " | Fecha: " + fecha.format(FORMATO_FECHA) +
                " | Perro: " + evaluacion.getPerro().getNombre() +
                " | Postulante: " + evaluacion.getPostulante().getNombre() +
                " | Estado: " + estado +
                " | Descripcion: " + descripcion;
    }
}
