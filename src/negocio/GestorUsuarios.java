package negocio;

import java.util.ArrayList;
import excepciones.*;
import modelo.*;


public class GestorUsuarios {

    private Sistema sistema;

    public GestorUsuarios(Sistema sistema) {
        this.sistema = sistema;
    }

    

    public Usuario iniciarSesion(String usuario, String clave) throws AutenticacionException {
        if (usuario == null || usuario.trim().isEmpty() ||
            clave == null || clave.trim().isEmpty()) {
            throw new AutenticacionException("Usuario y contraseña son obligatorios.");
        }

        Usuario encontrado = buscarUsuarioPorLogin(usuario.trim());
        if (encontrado == null || !encontrado.validarAcceso(usuario.trim(), clave)) {
            throw new AutenticacionException("Usuario o contraseña incorrectos.");
        }
        if (!encontrado.isActivo()) {
            if (encontrado instanceof Postulante) {
                Postulante p = (Postulante) encontrado;
                if (p.getEstadoPostulante() == Postulante.EstadoPostulante.INHABILITADO) {
                    throw new AutenticacionException("Este usuario ha sido inhabilitado manualmente por el administrador.");
                }
            }
            throw new AutenticacionException("Este usuario se encuentra inhabilitado. Contacte al administrador.");
        }
        return encontrado;
    }

    

    public void registrarAdministrador(String usuario, String clave)
            throws ValidacionException, RegistroDuplicadoException {
        validarCredenciales(usuario, clave);
        verificarLoginDisponible(usuario);
        sistema.getUsuarios().add(new Administrador(usuario.trim(), clave));
    }



    public void recuperarClave(String usuario, String respuesta, String nuevaClave)
            throws EntidadNoEncontradaException, ValidacionException {
        Usuario u = buscarUsuarioPorLoginObligatorio(usuario);
        if (respuesta == null || respuesta.trim().isEmpty()) {
            throw new ValidacionException("La respuesta de seguridad es obligatoria.");
        }
        if (!u.getRespuestaSeguridad().equalsIgnoreCase(respuesta.trim())) {
            throw new ValidacionException("La respuesta de seguridad es incorrecta.");
        }
        validarCredenciales(u.getUsuario(), nuevaClave);
        u.setClave(nuevaClave);
    }

    public void registrarEvaluador(String usuario, String clave)
            throws ValidacionException, RegistroDuplicadoException {
        validarCredenciales(usuario, clave);
        verificarLoginDisponible(usuario);
        sistema.getUsuarios().add(new Evaluador(usuario.trim(), clave));
    }

    public void registrarVeterinario(String usuario, String clave, String especialidad)
            throws ValidacionException, RegistroDuplicadoException {
        validarCredenciales(usuario, clave);
        verificarLoginDisponible(usuario);
        String esp = "General";
        if (especialidad != null && !especialidad.trim().isEmpty()) {
            esp = especialidad.trim();
        }
        sistema.getUsuarios().add(new Veterinario(usuario.trim(), clave, esp));
    }

    public void registrarEspecialistaConducta(String usuario, String clave)
            throws ValidacionException, RegistroDuplicadoException {
        validarCredenciales(usuario, clave);
        verificarLoginDisponible(usuario);
        sistema.getUsuarios().add(new EspecialistaConducta(usuario.trim(), clave));
    }

    

    public void eliminarUsuario(String usuario)
            throws EntidadNoEncontradaException, OperacionInvalidaException {
        Usuario u = buscarUsuarioPorLoginObligatorio(usuario);
        if (u instanceof Administrador) {
            throw new OperacionInvalidaException("No se puede eliminar al administrador.");
        }
        sistema.getUsuarios().remove(u);
    }

    public void desactivarUsuario(String usuario)
            throws EntidadNoEncontradaException, OperacionInvalidaException {
        Usuario u = buscarUsuarioPorLoginObligatorio(usuario);
        if (u instanceof Administrador) {
            throw new OperacionInvalidaException("No se puede desactivar al administrador.");
        }
        u.setActivo(false);
    }

    public void activarUsuario(String usuario) throws EntidadNoEncontradaException {
        buscarUsuarioPorLoginObligatorio(usuario).setActivo(true);
    }

    

    public Usuario buscarUsuarioPorLogin(String login) {
        for (Usuario u : sistema.getUsuarios()) {
            if (u.getUsuario().equalsIgnoreCase(login)) {
                return u;
            }
        }
        for (Postulante p : sistema.getPostulantes()) {
            if (p.getUsuario().equalsIgnoreCase(login)) {
                return p;
            }
        }
        return null;
    }

    public Usuario buscarUsuarioPorLoginObligatorio(String login)
            throws EntidadNoEncontradaException {
        Usuario u = buscarUsuarioPorLogin(login);
        if (u == null) {
            throw new EntidadNoEncontradaException(
                    "No existe un usuario con el login '" + login + "'.");
        }
        return u;
    }

    

    public ArrayList<Usuario> listarTodos() {
        return sistema.getUsuarios();
    }





    

    public static void validarCredenciales(String usuario, String clave) throws ValidacionException {
        if (usuario == null || usuario.trim().isEmpty()) {
            throw new ValidacionException("El nombre de usuario es obligatorio.");
        }
        if (!usuario.trim().matches(".*[a-zA-ZáéíóúÁÉÍÓÚñÑüÜ].*")) {
            throw new ValidacionException("El nombre de usuario debe contener al menos una letra.");
        }
        if (clave == null || clave.trim().isEmpty()) {
            throw new ValidacionException("La contraseña es obligatoria.");
        }
        if (clave.length() < 8) {
            throw new ValidacionException("La contraseña debe tener mínimo 8 caracteres.");
        }
        if (!clave.matches(".*[0-9].*")) {
            throw new ValidacionException("La contraseña debe incluir al menos un número.");
        }
        if (!clave.matches(".*[^a-zA-Z0-9].*")) {
            throw new ValidacionException("La contraseña debe incluir al menos un signo especial.");
        }
    }

    private void verificarLoginDisponible(String login) throws RegistroDuplicadoException {
        if (buscarUsuarioPorLogin(login) != null) {
            throw new RegistroDuplicadoException("El nombre de usuario '" + login + "' ya está en uso.");
        }
    }
}
