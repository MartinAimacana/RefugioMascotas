package negocio;

import java.util.ArrayList;
import excepciones.*;
import modelo.*;


public class GestorSolicitudes {

    private Sistema sistema;

    public GestorSolicitudes(Sistema sistema) {
        this.sistema = sistema;
    }

    public Solicitud registrarSolicitud(Postulante postulante, Perro perro,
                                        Solicitud.Preferencia preferencia)
            throws OperacionInvalidaException, ValidacionException {

        if (postulante.isInhabilitado()) {
            throw new OperacionInvalidaException(
                    "El postulante está inhabilitado y no puede registrar una solicitud.");
        }
        if (perro.isRetirado()) {
            throw new OperacionInvalidaException(
                    "Este perro ya fue adoptado y no está disponible.");
        }
        if (!perro.getEstadoCaso().equalsIgnoreCase("Listo para evaluacion")) {
            throw new OperacionInvalidaException(
                    "Este perro se encuentra en recuperación y no está disponible para solicitudes de adopción.");
        }

        Solicitud.Preferencia prefCalculada = Solicitud.Preferencia.PRINCIPAL;
        for (Solicitud s : postulante.getSolicitudes()) {
            if (s.getPreferencia() == Solicitud.Preferencia.PRINCIPAL) {
                prefCalculada = Solicitud.Preferencia.SECUNDARIA;
                break;
            }
        }

        Solicitud existente = postulante.obtenerSolicitudDe(perro.getCodigo());
        if (existente != null) {
            existente.setPreferencia(prefCalculada);
            return existente;
        }

        Solicitud solicitud = new Solicitud(postulante, perro, prefCalculada);
        postulante.agregarSolicitud(solicitud);
        sistema.getSolicitudes().add(solicitud);
        return solicitud;
    }

    public void retirarSolicitud(Postulante postulante, int codigoPerro)
            throws EntidadNoEncontradaException, excepciones.OperacionInvalidaException {
        if (!postulante.tieneSolicitudDe(codigoPerro)) {
            throw new EntidadNoEncontradaException(
                    "El postulante no tiene una solicitud registrada en ese perro.");
        }
        
        for (Evaluacion ev : sistema.getEvaluaciones()) {
            if (ev.getPerro().getCodigo() == codigoPerro &&
                ev.getPostulante().getCedula().equals(postulante.getCedula())) {
                if (ev.getDecision().equalsIgnoreCase("Pendiente")) {
                    throw new excepciones.OperacionInvalidaException(
                        "No puedes retirar esta solicitud: ya existe una evaluación en curso para este perro. Contacta al evaluador.");
                }
                if (ev.getDecision().equalsIgnoreCase("Aprobado")) {
                    throw new excepciones.OperacionInvalidaException(
                        "No puedes retirar esta solicitud: la adopción ya fue aprobada.");
                }
            }
        }
        postulante.eliminarSolicitud(codigoPerro);

        for (int i = sistema.getSolicitudes().size() - 1; i >= 0; i--) {
            Solicitud s = sistema.getSolicitudes().get(i);
            if (s.getPostulante().getCedula().equals(postulante.getCedula()) &&
                s.getPerro().getCodigo() == codigoPerro) {
                sistema.getSolicitudes().remove(i);
            }
        }
    }

    public ArrayList<Solicitud> listarSolicitudesActivas() {
        ArrayList<Solicitud> r = new ArrayList<Solicitud>();
        for (Solicitud s : sistema.getSolicitudes()) {
            if (!s.getPerro().isRetirado() && !s.getPostulante().isInhabilitado()) {
                r.add(s);
            }
        }
        return r;
    }


    public ArrayList<Solicitud> solicitudesDePostulante(String cedula) {
        ArrayList<Solicitud> r = new ArrayList<Solicitud>();
        for (Solicitud s : sistema.getSolicitudes()) {
            if (s.getPostulante().getCedula().equals(cedula)) {
                r.add(s);
            }
        }
        return r;
    }

    public int totalSolicitudesPostulante(String cedula) {
        return solicitudesDePostulante(cedula).size();
    }


    public void cerrarSolicitudesPorPerro(int codigoPerro) {
        for (int i = sistema.getSolicitudes().size() - 1; i >= 0; i--) {
            Solicitud s = sistema.getSolicitudes().get(i);
            if (s.getPerro().getCodigo() == codigoPerro) {
                boolean esAprobada = false;
                for (Evaluacion ev : sistema.getEvaluaciones()) {
                    if (ev.getPerro().getCodigo() == codigoPerro &&
                        ev.getPostulante().getCedula().equals(s.getPostulante().getCedula()) &&
                        ev.getDecision().equalsIgnoreCase("Aprobado")) {
                        esAprobada = true;
                        break;
                    }
                }
                if (!esAprobada) {
                    s.getPostulante().eliminarSolicitud(codigoPerro);
                    sistema.getSolicitudes().remove(i);
                }
            }
        }
    }
}
