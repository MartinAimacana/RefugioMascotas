package modelo;

public class Administrador extends Usuario {

    public Administrador(String usuario, String clave) {
        super(usuario, clave);
    }

    @Override
    public Rol getRolEnum() { return Rol.ADMINISTRADOR; }

    @Override
    public String getRol() { return "Administrador"; }

    @Override
    public String toString() { return super.toString(); }
}
