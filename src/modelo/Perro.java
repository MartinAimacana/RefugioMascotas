package modelo;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;
import estructuras.ListaEnlazada;

public class Perro implements Serializable {
    private static final long serialVersionUID = 1L;

    
    public static final String[] SALUD_VALORES     = {"Buena", "Regular", "Delicada"};
    public static final String[] CONDUCTA_VALORES  = {"Tranquila", "Nerviosa", "Agresiva"};
    public static final String[] ENERGIA_VALORES   = {"Baja", "Media", "Alta"};
    public static final String[] TAMANO_VALORES    = {"Pequeño", "Mediano", "Grande"};
    public static final String[] UNIDAD_EDAD       = {"meses", "años"};

    
    private int    codigo;
    private String nombre;
    private int    edad;
    private String unidadEdad;
    private String tamano;
    private String salud;
    private String detallesSalud;   
    private String conducta;
    private String energia;
    private boolean conviveNinos;
    private boolean conviveOtrosAnimales;
    private String estadoCaso;
    private boolean retirado;

    private List<Evaluacion> historialEvaluaciones;
    private ListaEnlazada<String> historialControles;

    public Perro(int codigo, String nombre, int edad, String unidadEdad,
                 String tamano, String salud, String detallesSalud,
                 String conducta, String energia,
                 boolean conviveNinos, boolean conviveOtrosAnimales) {
        this.codigo               = codigo;
        this.nombre               = nombre;
        this.edad                 = edad;
        this.unidadEdad           = unidadEdad;
        this.tamano               = tamano;
        this.salud                = salud;
        this.detallesSalud        = detallesSalud == null ? "" : detallesSalud;
        this.conducta             = conducta;
        this.energia              = energia;
        this.conviveNinos         = conviveNinos;
        this.conviveOtrosAnimales = conviveOtrosAnimales;
        this.retirado             = false;
        this.historialEvaluaciones = new ArrayList<>();
        this.historialControles   = new ListaEnlazada<>();
        this.estadoCaso           = calcularEstadoInicial();
    }


    
    private String calcularEstadoInicial() {
        if (salud.equalsIgnoreCase("Delicada") || conducta.equalsIgnoreCase("Agresiva") ||
            salud.equalsIgnoreCase("Regular") || conducta.equalsIgnoreCase("Nerviosa")) {
            return "En recuperacion";
        }
        return "Listo para evaluacion";
    }

    
    public void registrarEvaluacion(Evaluacion ev) { historialEvaluaciones.add(ev); }
    public List<Evaluacion> getHistorialEvaluaciones() { return historialEvaluaciones; }

    public ListaEnlazada<String> getHistorialControles() {
        if (historialControles == null) {
            historialControles = new ListaEnlazada<>();
        }
        return historialControles;
    }
    public void agregarControl(String control) {
        getHistorialControles().agregar(control);
    }

    public int contarControlesRecursivo() {
        return getHistorialControles().contarRecursivo();
    }

    
    public void retirarDelProceso() {
        this.retirado   = true;
        this.estadoCaso = "Aprobado";
    }

    
    public int    getCodigo()              { return codigo; }
    public String getNombre()              { return nombre; }
    public void   setNombre(String n)      { this.nombre = n; }
    public int    getEdad()                { return edad; }
    public void   setEdad(int e)           { this.edad = e; }
    public String getUnidadEdad()          { return unidadEdad; }
    public void   setUnidadEdad(String u)  { this.unidadEdad = u; }
    public String getTamano()              { return tamano; }
    public void   setTamano(String t)      { this.tamano = t; }

    public String getSalud()               { return salud; }
    public void setSalud(String s) {
        this.salud = s;
        recalcularEstadoCaso();
    }

    public String getDetallesSalud() { return detallesSalud; }
    public void   setDetallesSalud(String d){ this.detallesSalud = d == null ? "" : d; }

    public String getConducta()            { return conducta; }
    
    public void setConducta(String c) {
        this.conducta = c;
        recalcularEstadoCaso();
    }

    private void recalcularEstadoCaso() {
        if (!retirado) {
            if (conducta.equalsIgnoreCase("Agresiva") || salud.equalsIgnoreCase("Delicada") ||
                salud.equalsIgnoreCase("Regular") || conducta.equalsIgnoreCase("Nerviosa")) {
                this.estadoCaso = "En recuperacion";
            } else {
                this.estadoCaso = "Listo para evaluacion";
            }
        }
    }

    public String getEnergia()             { return energia; }
    public void   setEnergia(String e)     { this.energia = e; }
    public boolean isConviveNinos()        { return conviveNinos; }
    public void    setConviveNinos(boolean b) { this.conviveNinos = b; }
    public boolean isConviveOtrosAnimales(){ return conviveOtrosAnimales; }
    public void    setConviveOtrosAnimales(boolean b) { this.conviveOtrosAnimales = b; }

    public String getEstadoCaso()          { return estadoCaso; }
    public void   setEstadoCaso(String e)  { this.estadoCaso = e; }
    public boolean isRetirado()            { return retirado; }

    
    
    public boolean necesitaAtencionVeterinaria() {
        return salud.equalsIgnoreCase("Delicada") || salud.equalsIgnoreCase("Regular");
    }

    
    public boolean necesitaAtencionConducta() {
        return conducta.equalsIgnoreCase("Nerviosa") || conducta.equalsIgnoreCase("Agresiva");
    }

    @Override
    public String toString() {
        return "Codigo: " + codigo +
               " | Nombre: " + nombre +
               " | Edad: " + edad + " " + unidadEdad +
               " | Tamaño: " + tamano +
               " | Salud: " + salud +
               ((!detallesSalud.isEmpty()) ? " (" + detallesSalud + ")" : "") +
               " | Conducta: " + conducta +
               " | Energia: " + energia +
               " | Niños: " + (conviveNinos ? "Si" : "No") +
               " | OtrosAnimales: " + (conviveOtrosAnimales ? "Si" : "No") +
               " | Estado: " + estadoCaso +
               (retirado ? " | RETIRADO" : "");
    }
}
