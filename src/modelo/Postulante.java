package modelo;

import java.util.ArrayList;
import java.util.List;


public class Postulante extends Usuario {

    public enum EstadoPostulante {
        ACTIVO("Activo"),
        INHABILITADO("Inhabilitado");

        private final String etiqueta;
        EstadoPostulante(String etiqueta) { this.etiqueta = etiqueta; }
        public String getEtiqueta()       { return etiqueta; }
    }

    private String cedula;
    private String nombre;
    private String vivienda;
    private String tiempoDisponible;
    private String experiencia;
    private boolean tieneNinos;
    private boolean tieneOtrasMascotas;
    private String motivo;
    private EstadoPostulante estadoPostulante;

    private List<Evaluacion>    historialEvaluaciones;
    private List<Solicitud>     solicitudes;

    
    public Postulante(String cedula, String nombre, String vivienda,
                      String tiempoDisponible, String experiencia,
                      boolean tieneNinos, boolean tieneOtrasMascotas,
                      String motivo, String usuarioLogin, String claveLogin) {
        super(usuarioLogin, claveLogin);
        this.cedula              = cedula;
        this.nombre              = nombre;
        this.vivienda            = vivienda;
        this.tiempoDisponible    = tiempoDisponible;
        this.experiencia         = experiencia;
        this.tieneNinos          = tieneNinos;
        this.tieneOtrasMascotas  = tieneOtrasMascotas;
        this.motivo              = motivo;
        this.estadoPostulante    = EstadoPostulante.ACTIVO;
        this.historialEvaluaciones = new ArrayList<>();
        this.solicitudes         = new ArrayList<>();
    }

    
    public void registrarEvaluacion(Evaluacion ev) { historialEvaluaciones.add(ev); }
    public List<Evaluacion> getHistorialEvaluaciones() { return historialEvaluaciones; }

    
    public List<Solicitud> getSolicitudes() { return solicitudes; }

    public void agregarSolicitud(Solicitud solicitud) { solicitudes.add(solicitud); }

    public boolean tieneSolicitudDe(int codigoPerro) {
        for (Solicitud s : solicitudes) {
            if (s.getPerro().getCodigo() == codigoPerro) return true;
        }
        return false;
    }

    public Solicitud obtenerSolicitudDe(int codigoPerro) {
        for (Solicitud s : solicitudes) {
            if (s.getPerro().getCodigo() == codigoPerro) return s;
        }
        return null;
    }

    public void eliminarSolicitud(int codigoPerro) {
        for (int i = solicitudes.size() - 1; i >= 0; i--) {
            Solicitud s = solicitudes.get(i);
            if (s.getPerro().getCodigo() == codigoPerro) {
                solicitudes.remove(i);
            }
        }
    }

    
    public EstadoPostulante getEstadoPostulante()       { return estadoPostulante; }
    public boolean isInhabilitado()                     { return estadoPostulante != EstadoPostulante.ACTIVO; }



    public void inhabilitarManualmente() {
        this.estadoPostulante = EstadoPostulante.INHABILITADO;
        setActivo(false);
    }

    public void reactivar() {
        this.estadoPostulante = EstadoPostulante.ACTIVO;
        setActivo(true);
    }

    
    public String getCedula()            { return cedula; }
    public String getNombre()            { return nombre; }
    public void   setNombre(String n)    { this.nombre = n; }
    public String getVivienda()          { return vivienda; }
    public void   setVivienda(String v)  { this.vivienda = v; }
    public String getTiempoDisponible()  { return tiempoDisponible; }
    public void   setTiempoDisponible(String t) { this.tiempoDisponible = t; }
    public String getExperiencia()       { return experiencia; }
    public void   setExperiencia(String e){ this.experiencia = e; }
    public boolean isTieneNinos()        { return tieneNinos; }
    public void   setTieneNinos(boolean b){ this.tieneNinos = b; }
    public boolean isTieneOtrasMascotas(){ return tieneOtrasMascotas; }
    public void   setTieneOtrasMascotas(boolean b){ this.tieneOtrasMascotas = b; }
    public String getMotivo()            { return motivo; }
    public void   setMotivo(String m)    { this.motivo = m; }

    
    @Override public Rol getRolEnum() { return Rol.POSTULANTE; }
    @Override public String getRol()  { return "Postulante"; }

    @Override
    public String toString() {
        return "Cedula: " + cedula +
               " | Nombre: " + nombre +
               " | Vivienda: " + vivienda +
               " | Tiempo: " + tiempoDisponible +
               " | Experiencia: " + experiencia +
               " | Ninos: " + (tieneNinos ? "Si" : "No") +
               " | OtrasMascotas: " + (tieneOtrasMascotas ? "Si" : "No") +
               " | Motivo: " + motivo +
               " | Estado: " + estadoPostulante.getEtiqueta() +
               " | Solicitudes: " + solicitudes.size() + " perros";
    }
}
