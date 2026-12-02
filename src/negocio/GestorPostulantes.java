package negocio;

import java.util.ArrayList;
import excepciones.*;
import modelo.*;


public class GestorPostulantes {

    private Sistema sistema;
    private GestorUsuarios gestorUsuarios;

    public GestorPostulantes(Sistema sistema, GestorUsuarios gestorUsuarios) {
        this.sistema = sistema;
        this.gestorUsuarios = gestorUsuarios;
    }

    public Postulante registrarPostulante(String cedula, String nombre,
                                          String vivienda, String tiempoDisponible,
                                          String experiencia, boolean tieneNinos,
                                          boolean tieneOtrasMascotas, String motivo,
                                          String usuarioLogin, String claveLogin)
            throws ValidacionException, RegistroDuplicadoException {
        return registrarPostulante(cedula, nombre, vivienda, tiempoDisponible, experiencia,
                tieneNinos, tieneOtrasMascotas, motivo, usuarioLogin, claveLogin,
                "¿Nombre de tu primera mascota?", "fido");
    }

    public Postulante registrarPostulante(String cedula, String nombre,
                                          String vivienda, String tiempoDisponible,
                                          String experiencia, boolean tieneNinos,
                                          boolean tieneOtrasMascotas, String motivo,
                                          String usuarioLogin, String claveLogin,
                                          String pregunta, String respuesta)
            throws ValidacionException, RegistroDuplicadoException {

        validarCedulaEcuatoriana(cedula);
        validarNombrePersona(nombre);
        validarCampoRequerido(vivienda, "tipo de vivienda");
        validarCampoRequerido(tiempoDisponible, "tiempo disponible");
        validarCampoRequerido(experiencia, "experiencia");
        validarCampoRequerido(motivo, "motivo de adopción");
        validarCampoRequerido(pregunta, "pregunta de seguridad");
        validarCampoRequerido(respuesta, "respuesta de seguridad");
        GestorUsuarios.validarCredenciales(usuarioLogin, claveLogin);

        if (buscarPorCedula(cedula) != null) {
            throw new RegistroDuplicadoException(
                    "Ya existe un postulante con la cédula " + cedula + ".");
        }
        if (gestorUsuarios.buscarUsuarioPorLogin(usuarioLogin) != null) {
            throw new RegistroDuplicadoException(
                    "El nombre de usuario '" + usuarioLogin + "' ya está en uso.");
        }

        Postulante p = new Postulante(cedula, nombre.trim(), vivienda, tiempoDisponible,
                experiencia, tieneNinos, tieneOtrasMascotas, motivo.trim(),
                usuarioLogin.trim(), claveLogin);
        p.setPreguntaSeguridad(pregunta.trim());
        p.setRespuestaSeguridad(respuesta.trim());

        sistema.getPostulantes().add(p);
        return p;
    }


    
    public void eliminarPostulante(String cedula)
            throws EntidadNoEncontradaException, OperacionInvalidaException {

        Postulante p = buscarPorCedulaObligatorio(cedula);
        if (p.isInhabilitado()) {
            throw new OperacionInvalidaException(
                    "El postulante ya realizó una adopción. Debe quedar inhabilitado, no eliminado.");
        }

        for (Evaluacion ev : sistema.getEvaluaciones()) {
            if (ev.getPostulante().getCedula().equals(cedula) &&
                ev.getDecision().equalsIgnoreCase("Aprobado")) {
                throw new OperacionInvalidaException(
                        "No se puede eliminar: el postulante tiene una adopción aprobada.");
            }
        }

        limpiarSolicitudesDelPostulante(p);
        limpiarEvaluacionesDelPostulante(p);
        sistema.getPostulantes().remove(p);
    }



    public void desactivarPostulante(String cedula)
            throws EntidadNoEncontradaException, OperacionInvalidaException {
        Postulante p = buscarPorCedulaObligatorio(cedula);
        if (p.isInhabilitado()) {
            throw new OperacionInvalidaException("El postulante ya se encuentra inhabilitado.");
        }
        p.inhabilitarManualmente();
    }

    public void reactivarPostulante(String cedula) throws EntidadNoEncontradaException {
        Postulante p = buscarPorCedulaObligatorio(cedula);
        p.reactivar();
    }

    public Postulante buscarPorCedula(String cedula) {
        for (Postulante p : sistema.getPostulantes()) {
            if (p.getCedula().equals(cedula)) {
                return p;
            }
        }
        return null;
    }

    public Postulante buscarPorCedulaObligatorio(String cedula)
            throws EntidadNoEncontradaException {
        Postulante p = buscarPorCedula(cedula);
        if (p == null) {
            throw new EntidadNoEncontradaException(
                    "No existe un postulante con la cédula " + cedula + ".");
        }
        return p;
    }

    public ArrayList<Postulante> listarTodos() {
        return sistema.getPostulantes();
    }


    public static void validarCedulaEcuatoriana(String cedula) throws ValidacionException {
        if (cedula == null || !cedula.matches("\\d{10}")) {
            throw new ValidacionException("La cédula debe contener exactamente 10 dígitos numéricos.");
        }

        int provincia = Integer.parseInt(cedula.substring(0, 2));
        if (provincia < 1 || provincia > 24) {
            throw new ValidacionException(
                    "Los dos primeros dígitos de la cédula no corresponden a ninguna provincia ecuatoriana (01-24).");
        }

        int tercerDigito = Integer.parseInt(cedula.substring(2, 3));
        if (tercerDigito >= 6) {
            throw new ValidacionException(
                    "El tercer dígito de la cédula no es válido para persona natural (debe ser 0-5).");
        }

        int[] coeficientes = {2, 1, 2, 1, 2, 1, 2, 1, 2};
        int suma = 0;
        for (int i = 0; i < 9; i++) {
            int valor = Integer.parseInt(cedula.substring(i, i + 1)) * coeficientes[i];
            if (valor >= 10) {
                valor -= 9;
            }
            suma += valor;
        }

        int digitoVerificador = Integer.parseInt(cedula.substring(9, 10));
        int residuo = suma % 10;
        int calculado;
        if (residuo == 0) {
            calculado = 0;
        } else {
            calculado = 10 - residuo;
        }

        if (calculado != digitoVerificador) {
            throw new ValidacionException("La cédula ingresada no es válida (dígito verificador incorrecto).");
        }
    }

    private void limpiarSolicitudesDelPostulante(Postulante p) {
        for (int i = sistema.getSolicitudes().size() - 1; i >= 0; i--) {
            Solicitud s = sistema.getSolicitudes().get(i);
            if (s.getPostulante().getCedula().equals(p.getCedula())) {
                sistema.getSolicitudes().remove(i);
            }
        }
        p.getSolicitudes().clear();
    }

    private void limpiarEvaluacionesDelPostulante(Postulante p) {
        for (int i = sistema.getEvaluaciones().size() - 1; i >= 0; i--) {
            Evaluacion ev = sistema.getEvaluaciones().get(i);
            if (ev.getPostulante().getCedula().equals(p.getCedula())) {
                ev.getPerro().getHistorialEvaluaciones().remove(ev);
                sistema.getEvaluaciones().remove(i);
            }
        }
        p.getHistorialEvaluaciones().clear();
    }

    private void validarNombrePersona(String nombre) throws ValidacionException {
        if (nombre == null || nombre.trim().isEmpty()) {
            throw new ValidacionException("El nombre es obligatorio.");
        }
        if (!nombre.trim().matches("[a-zA-ZáéíóúÁÉÍÓÚñÑüÜ ]+")) {
            throw new ValidacionException("El nombre solo puede contener letras y espacios.");
        }
    }

    private void validarCampoRequerido(String valor, String campo) throws ValidacionException {
        if (valor == null || valor.trim().isEmpty()) {
            throw new ValidacionException("El campo '" + campo + "' es obligatorio.");
        }
    }
}
