package modelo;


public class EspecialistaConducta extends Usuario {

    private int revisionesRealizadas = 0;

    public EspecialistaConducta(String usuario, String clave) {
        super(usuario, clave);
    }

    public void sumarRevision() { revisionesRealizadas++; }
    public int getRevisionesRealizadas() { return revisionesRealizadas; }

    @Override public Rol getRolEnum() { return Rol.ESPECIALISTA_CONDUCTA; }
    @Override public String getRol()  { return "Especialista Conducta"; }
    @Override public String toString(){ return super.toString(); }
}
