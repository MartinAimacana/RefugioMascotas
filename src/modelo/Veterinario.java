package modelo;


public class Veterinario extends Usuario {

    private String especialidad;
    private int revisionesRealizadas = 0;

    public Veterinario(String usuario, String clave, String especialidad) {
        super(usuario, clave);
        this.especialidad = especialidad == null ? "" : especialidad;
    }

    public Veterinario(String usuario, String clave) {
        this(usuario, clave, "General");
    }

    public void sumarRevision() { revisionesRealizadas++; }
    public int getRevisionesRealizadas() { return revisionesRealizadas; }

    public String getEspecialidad() { return especialidad; }
    public void setEspecialidad(String especialidad) { this.especialidad = especialidad; }

    @Override public Rol getRolEnum() { return Rol.VETERINARIO; }
    @Override public String getRol()  { return "Veterinario"; }

    @Override
    public String toString() {
        return super.toString() + " | Especialidad: " + especialidad;
    }
}
