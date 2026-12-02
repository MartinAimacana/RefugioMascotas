package modelo;

import java.io.Serializable;

public abstract class Usuario implements Serializable {
    private static final long serialVersionUID = 1L;

    public enum Rol {
        ADMINISTRADOR,
        EVALUADOR,
        VETERINARIO,
        ESPECIALISTA_CONDUCTA,
        POSTULANTE
    }

    private String usuario;
    private String clave;
    private boolean activo;
    private String preguntaSeguridad = "";
    private String respuestaSeguridad = "";

    public Usuario(String usuario, String clave) {
        this.usuario = usuario;
        this.clave = clave;
        this.activo = true;
    }

    public String getUsuario() {
        return usuario;
    }

    public String getClave() {
        return clave;
    }

    public void setClave(String c) {
        this.clave = c;
    }

    public String getPreguntaSeguridad() {
        return preguntaSeguridad;
    }

    public void setPreguntaSeguridad(String p) {
        this.preguntaSeguridad = p;
    }

    public String getRespuestaSeguridad() {
        return respuestaSeguridad;
    }

    public void setRespuestaSeguridad(String r) {
        this.respuestaSeguridad = r;
    }

    public boolean isActivo() {
        return activo;
    }

    public void setActivo(boolean activo) {
        this.activo = activo;
    }

    public boolean validarAcceso(String usuario, String clave) {
        return this.usuario.equals(usuario) && this.clave.equals(clave);
    }

    public abstract Rol getRolEnum();

    public String getRol() {
        return getRolEnum().name();
    }

    @Override
    public String toString() {
        return "Usuario: " + usuario + " | Rol: " + getRol();
    }
}
