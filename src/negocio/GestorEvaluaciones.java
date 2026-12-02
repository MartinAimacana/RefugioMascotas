package negocio;

import java.util.ArrayList;
import java.time.LocalDate;
import estructuras.AlgoritmosBusquedaOrdenamiento;
import excepciones.*;
import modelo.*;

public class GestorEvaluaciones {

    private static final int PUNTAJE_BASE = 50;
    private static final int BONUS_SALUD_BUENA = 10;
    private static final int PENALIZACION_SALUD_DELICADA = 15;
    private static final int BONUS_CONDUCTA_TRANQUILA = 15;
    private static final int PENALIZACION_CONDUCTA_NERVIOSA = 5;
    private static final int PENALIZACION_CONDUCTA_AGRESIVA = 20;
    private static final int PENALIZACION_ENERGIA_ALTA_TIEMPO_BAJO = 20;
    private static final int BONUS_ENERGIA_ALTA_TIEMPO_ALTO = 15;
    private static final int BONUS_COMPATIBILIDAD_GENERAL = 5;
    private static final int PENALIZACION_TAMANO_VIVIENDA = 15;
    private static final int BONUS_TAMANO_VIVIENDA = 10;
    private static final int BONUS_CONVIVENCIA_NINOS = 10;
    private static final int PENALIZACION_CONVIVENCIA_NINOS = 20;
    private static final int BONUS_CONVIVENCIA_MASCOTAS = 10;
    private static final int PENALIZACION_CONVIVENCIA_MASCOTAS = 10;
    private static final int BONUS_EXPERIENCIA_ALTA = 10;
    private static final int PENALIZACION_SIN_EXPERIENCIA_COMPLEJO = 15;
    private static final int PUNTAJE_MINIMO_APROBACION = 80;

    public static final String[] DECISIONES_VALIDAS = {
            "Aprobado", "Requiere entrevista",
            "Requiere visita domiciliaria", "Rechazado"
    };

    private Sistema sistema;
    private GestorPostulantes gestorPostulantes;
    private GestorSolicitudes gestorSolicitudes;

    public GestorEvaluaciones(Sistema sistema, GestorPostulantes gestorPostulantes) {
        this.sistema = sistema;
        this.gestorPostulantes = gestorPostulantes;
        this.gestorSolicitudes = new GestorSolicitudes(sistema);
    }

    public Evaluacion evaluarCompatibilidad(Perro perro, Postulante postulante,
            Evaluador evaluador)
            throws OperacionInvalidaException {
        validarSolicitudEvaluable(perro, postulante);

        ResultadoCompatibilidad r = calcularCompatibilidad(perro, postulante);
        Evaluacion ev = new Evaluacion(sistema.generarCodigoEvaluacion(),
                perro, postulante, evaluador, r.puntaje, r.resultado, r.recomendacion);

        sistema.getEvaluaciones().add(ev);
        perro.registrarEvaluacion(ev);
        postulante.registrarEvaluacion(ev);
        evaluador.registrarEvaluacionRealizada(ev);
        return ev;
    }

    public void registrarDecision(int codigoEvaluacion, String decision, String motivo,
            Evaluador evaluador)
            throws EntidadNoEncontradaException, ValidacionException {
        registrarDecision(codigoEvaluacion, decision, motivo, evaluador, LocalDate.now().plusMonths(3));
    }

    public void registrarDecision(int codigoEvaluacion, String decision, String motivo,
            Evaluador evaluador, LocalDate fechaPrimeraRevision)
            throws EntidadNoEncontradaException, ValidacionException {

        Evaluacion ev = buscarEvaluacion(codigoEvaluacion);

        if (!ev.getDecision().equalsIgnoreCase("Pendiente")) {
            throw new ValidacionException(
                    "Esta evaluación ya tiene una decisión registrada y no puede modificarse.");
        }
        if (!esDecisionValida(decision)) {
            throw new ValidacionException("Decisión no válida. Opciones: " +
                    String.join(", ", DECISIONES_VALIDAS));
        }
        if (decision.equalsIgnoreCase("Aprobado") &&
                ev.getPuntaje() < PUNTAJE_MINIMO_APROBACION) {
            throw new ValidacionException(
                    "No se puede aprobar directamente con menos de 80 puntos. " +
                            "Registre entrevista, visita domiciliaria o rechazo.");
        }
        if (!decision.equalsIgnoreCase("Aprobado") &&
                (motivo == null || motivo.trim().isEmpty())) {
            throw new ValidacionException(
                    "Debe registrar el motivo u observación de esta decisión.");
        }

        if (decision.equalsIgnoreCase("Aprobado")) {
            try {
                validarSolicitudBasica(ev.getPerro(), ev.getPostulante());
            } catch (OperacionInvalidaException ex) {
                throw new ValidacionException(ex.getMessage());
            }
            if (!ev.getPostulante().tieneSolicitudDe(ev.getPerro().getCodigo()))
                throw new ValidacionException("La solicitud ya no está activa.");
            if (calcularCompatibilidad(ev.getPerro(), ev.getPostulante()).puntaje < PUNTAJE_MINIMO_APROBACION)
                throw new ValidacionException("La compatibilidad actual es inferior a 80 puntos.");
        }

        ev.aplicarDecision(decision, motivo == null ? "" : motivo.trim());
        evaluador.sumarDecisionRegistrada();

        if (decision.equalsIgnoreCase("Aprobado")) {
            ev.getPerro().retirarDelProceso();
            gestorSolicitudes.cerrarSolicitudesPorPerro(ev.getPerro().getCodigo());


        }
    }

    public Evaluacion buscarEvaluacion(int codigo) throws EntidadNoEncontradaException {
        Evaluacion encontrada = AlgoritmosBusquedaOrdenamiento.busquedaBinariaEvaluacionPorCodigo(
                sistema.getEvaluaciones(), codigo);
        if (encontrada != null) {
            return encontrada;
        }
        throw new EntidadNoEncontradaException(
                "No existe una evaluación con el código " + codigo + ".");
    }

    public ArrayList<Evaluacion> listarTodas() {
        return sistema.getEvaluaciones();
    }

    public ArrayList<Evaluacion> listarOrdenadasPorPuntajeDesc() {
        ArrayList<Evaluacion> ordenadas = new ArrayList<>(sistema.getEvaluaciones());
        AlgoritmosBusquedaOrdenamiento.ordenarEvaluacionesPorPuntajeDescQuicksort(ordenadas);
        return ordenadas;
    }

    public int contarMovimientosRecursivo(int codigoEvaluacion) throws EntidadNoEncontradaException {
        return buscarEvaluacion(codigoEvaluacion).contarMovimientosRecursivo();
    }

    public ArrayList<Evaluacion> listarAprobadas() {
        ArrayList<Evaluacion> r = new ArrayList<Evaluacion>();
        for (Evaluacion ev : sistema.getEvaluaciones()) {
            if (ev.getDecision().equalsIgnoreCase("Aprobado")) {
                r.add(ev);
            }
        }
        return r;
    }

    private void validarSolicitudEvaluable(Perro perro, Postulante postulante)
            throws OperacionInvalidaException {
        validarSolicitudBasica(perro, postulante);
        if (!postulante.tieneSolicitudDe(perro.getCodigo())) {
            throw new OperacionInvalidaException(
                    "No se puede evaluar una combinación inventada. " +
                            "El postulante primero debe registrar una solicitud de adopción para ese perro.");
        }
        for (Evaluacion ev : sistema.getEvaluaciones()) {
            if (ev.getPerro().getCodigo() == perro.getCodigo() &&
                    ev.getPostulante().getCedula().equals(postulante.getCedula())) {
                throw new OperacionInvalidaException(
                        "Ya existe una evaluación para esta combinación de perro y postulante.");
            }
        }
    }

    private void validarSolicitudBasica(Perro perro, Postulante postulante)
            throws OperacionInvalidaException {
        if (perro == null || postulante == null) {
            throw new OperacionInvalidaException("Debe seleccionar perro y postulante.");
        }
        if (perro.isRetirado()) {
            throw new OperacionInvalidaException(
                    "Este perro ya fue adoptado y está retirado del proceso.");
        }
        if (!perro.getEstadoCaso().equalsIgnoreCase("Listo para evaluacion")) {
            throw new OperacionInvalidaException(
                    "Este perro se encuentra en recuperación y no está listo para ser evaluado.");
        }
        if (postulante.isInhabilitado()) {
            throw new OperacionInvalidaException(
                    "El postulante está inhabilitado y no puede ser evaluado.");
        }
    }

    private ResultadoCompatibilidad calcularCompatibilidad(Perro perro, Postulante postulante) {
        int puntaje = PUNTAJE_BASE;
        ArrayList<String> detalles = new ArrayList<>();

        if (perro.getSalud().equalsIgnoreCase("Buena")) {
            puntaje += BONUS_SALUD_BUENA;
            detalles.add("- Salud del perro es Buena (+10 pts).");
        } else if (perro.getSalud().equalsIgnoreCase("Delicada")) {
            puntaje -= PENALIZACION_SALUD_DELICADA;
            detalles.add(
                    "- Salud del perro es Delicada (-15 pts): requiere diagnóstico clínico y tratamiento veterinario.");
        } else {
            detalles.add("- Salud del perro es Regular (sin alteración de puntaje).");
        }

        if (perro.getConducta().equalsIgnoreCase("Tranquila")) {
            puntaje += BONUS_CONDUCTA_TRANQUILA;
            detalles.add("- Conducta del perro es Tranquila (+15 pts).");
        } else if (perro.getConducta().equalsIgnoreCase("Nerviosa")) {
            puntaje -= PENALIZACION_CONDUCTA_NERVIOSA;
            detalles.add("- Conducta del perro es Nerviosa (-5 pts): requerirá adaptación gradual.");
        } else {
            puntaje -= PENALIZACION_CONDUCTA_AGRESIVA;
            detalles.add("- Conducta del perro es Agresiva (-20 pts): requiere rehabilitación conductual.");
        }

        if (perro.getEnergia().equalsIgnoreCase("Alta") &&
                postulante.getTiempoDisponible().equalsIgnoreCase("Bajo")) {
            puntaje -= PENALIZACION_ENERGIA_ALTA_TIEMPO_BAJO;
            detalles.add(
                    "- Perro de energía alta con postulante de tiempo disponible bajo (-20 pts): riesgo de estrés.");
        } else if (perro.getEnergia().equalsIgnoreCase("Alta") &&
                postulante.getTiempoDisponible().equalsIgnoreCase("Alto")) {
            puntaje += BONUS_ENERGIA_ALTA_TIEMPO_ALTO;
            detalles.add(
                    "- Perro de energía alta con postulante de tiempo disponible alto (+15 pts): ideal para combinación activa.");
        } else {
            puntaje += BONUS_COMPATIBILIDAD_GENERAL;
            detalles.add("- Compatibilidad de energía general y disponibilidad estable (+5 pts).");
        }

        if (perro.getTamano().equalsIgnoreCase("Grande") &&
                postulante.getVivienda().equalsIgnoreCase("Departamento")) {
            puntaje -= PENALIZACION_TAMANO_VIVIENDA;
            detalles.add(
                    "- Perro de tamaño grande con postulante que vive en departamento (-15 pts): espacio limitado.");
        } else {
            puntaje += BONUS_TAMANO_VIVIENDA;
            detalles.add("- El tamaño del perro (" + perro.getTamano().toLowerCase()
                    + ") es compatible con el tipo de vivienda (" + postulante.getVivienda().toLowerCase()
                    + ") (+10 pts).");
        }

        if (postulante.isTieneNinos()) {
            if (perro.isConviveNinos()) {
                puntaje += BONUS_CONVIVENCIA_NINOS;
                detalles.add("- Postulante tiene niños y el perro convive adecuadamente con menores (+10 pts).");
            } else {
                puntaje -= PENALIZACION_CONVIVENCIA_NINOS;
                detalles.add("- Postulante tiene niños pero el perro NO convive adecuadamente con niños (-20 pts).");
            }
        }

        if (postulante.isTieneOtrasMascotas()) {
            if (perro.isConviveOtrosAnimales()) {
                puntaje += BONUS_CONVIVENCIA_MASCOTAS;
                detalles.add(
                        "- Postulante tiene otras mascotas y el perro convive adecuadamente con otros animales (+10 pts).");
            } else {
                puntaje -= PENALIZACION_CONVIVENCIA_MASCOTAS;
                detalles.add("- Postulante tiene otras mascotas pero el perro NO tolera a otros animales (-10 pts).");
            }
        }

        if (postulante.getExperiencia().equalsIgnoreCase("Alta")) {
            puntaje += BONUS_EXPERIENCIA_ALTA;
            detalles.add("- Postulante tiene experiencia alta con mascotas (+10 pts).");
        } else if (postulante.getExperiencia().equalsIgnoreCase("Ninguna") &&
                (perro.getConducta().equalsIgnoreCase("Agresiva") ||
                        perro.getSalud().equalsIgnoreCase("Delicada"))) {
            puntaje -= PENALIZACION_SIN_EXPERIENCIA_COMPLEJO;
            detalles.add(
                    "- Postulante no tiene experiencia previa para manejar un caso de alta complejidad (-15 pts).");
        }

        if (puntaje < 0) {
            puntaje = 0;
        }
        if (puntaje > 100) {
            puntaje = 100;
        }

        String recomendacion = "Desglose de Compatibilidad (" + puntaje + "/100):\n" + String.join("\n", detalles);

        return new ResultadoCompatibilidad(puntaje, obtenerResultado(puntaje), recomendacion);
    }

    private String obtenerResultado(int puntaje) {
        if (puntaje >= 80) {
            return "Alta compatibilidad";
        }
        if (puntaje >= 60) {
            return "Compatibilidad media";
        }
        if (puntaje >= 40) {
            return "Riesgo medio";
        }
        return "No recomendable";
    }

    private boolean esDecisionValida(String decision) {
        for (String d : DECISIONES_VALIDAS) {
            if (d.equalsIgnoreCase(decision)) {
                return true;
            }
        }
        return false;
    }

    private class ResultadoCompatibilidad {
        private int puntaje;
        private String resultado;
        private String recomendacion;

        public ResultadoCompatibilidad(int puntaje, String resultado, String recomendacion) {
            this.puntaje = puntaje;
            this.resultado = resultado;
            this.recomendacion = recomendacion;
        }
    }
}
