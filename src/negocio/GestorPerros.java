package negocio;

import java.time.LocalDate;
import java.util.ArrayList;
import estructuras.AlgoritmosBusquedaOrdenamiento;
import excepciones.*;
import modelo.*;

public class GestorPerros {

    private Sistema sistema;

    public GestorPerros(Sistema sistema) {
        this.sistema = sistema;
    }

    public Perro crearCaso(String nombre, int edad, String unidadEdad,
            String tamano, String salud, String detallesSalud,
            String conducta, String energia,
            boolean conviveNinos, boolean conviveOtrosAnimales)
            throws ValidacionException {

        validarNombre(nombre);
        validarEdad(edad);
        validarCampoRequerido(unidadEdad, "unidad de edad");
        validarCampoRequerido(tamano, "tamaño");
        validarCampoRequerido(salud, "salud");
        validarCampoRequerido(conducta, "conducta");
        validarCampoRequerido(energia, "energía");

        if (salud.equalsIgnoreCase("Delicada")) {
            if (detallesSalud == null || detallesSalud.trim().isEmpty()) {
                throw new ValidacionException(
                        "Cuando la salud es 'Delicada' debe ingresar los detalles del diagnóstico.");
            }
        }

        for (Perro existente : sistema.getPerros()) {
            if (existente.getNombre().equalsIgnoreCase(nombre.trim())) {
                throw new ValidacionException(
                        "Ya existe un perro registrado con el nombre '" + nombre.trim() + "'.");
            }
        }

        Perro perro = new Perro(
                sistema.generarCodigoPerro(),
                nombre.trim(), edad, unidadEdad, tamano,
                salud, detallesSalud == null ? "" : detallesSalud.trim(),
                conducta, energia, conviveNinos, conviveOtrosAnimales);

        sistema.getPerros().add(perro);
        return perro;
    }


    public void actualizarSalud(int codigoPerro, String nuevaSalud, String detallesSalud,
            Usuario usuarioActual)
            throws ValidacionException, EntidadNoEncontradaException, PermisoException {

        verificarRolSalud(usuarioActual);
        Perro p = buscarPorCodigo(codigoPerro);

        validarCampoRequerido(nuevaSalud, "salud");
        if (!nuevaSalud.equalsIgnoreCase("Buena")) {
            if (detallesSalud == null || detallesSalud.trim().isEmpty()) {
                throw new ValidacionException(
                        "Debe especificar los detalles y observaciones de por qué no aprobó y qué le falta.");
            }
            p.setDetallesSalud(detallesSalud.trim());
        } else {
            p.setDetallesSalud("");
        }
        p.setSalud(nuevaSalud);
        recalcularEstado(p);

        if (usuarioActual instanceof Veterinario) {
            ((Veterinario) usuarioActual).sumarRevision();
        }

        int num = p.getHistorialControles().size() + 1;
        String fecha = LocalDate.now().toString();
        String obs = nuevaSalud.equalsIgnoreCase("Buena") ? "Recuperado/Sano" : detallesSalud.trim();
        p.agregarControl(
                "Control #" + num + " [" + fecha + "] - [Salud] Estado: " + nuevaSalud + ". Observación: " + obs);
    }

    public void actualizarConducta(int codigoPerro, String nuevaConducta, String observacion,
            Usuario usuarioActual)
            throws ValidacionException, EntidadNoEncontradaException, PermisoException {

        verificarRolConducta(usuarioActual);
        Perro p = buscarPorCodigo(codigoPerro);
        validarCampoRequerido(nuevaConducta, "conducta");

        if (!nuevaConducta.equalsIgnoreCase("Tranquila")) {
            if (observacion == null || observacion.trim().isEmpty()) {
                throw new ValidacionException(
                        "Debe especificar las observaciones de por qué no aprobó y qué le falta.");
            }
        }

        p.setConducta(nuevaConducta);

        if (usuarioActual instanceof EspecialistaConducta) {
            ((EspecialistaConducta) usuarioActual).sumarRevision();
        }

        int num = p.getHistorialControles().size() + 1;
        String fecha = LocalDate.now().toString();
        String obsDetalle = nuevaConducta.equalsIgnoreCase("Tranquila") ? "Apta/Tranquila" : (observacion.trim());
        p.agregarControl("Control #" + num + " [" + fecha + "] - [Conducta] Estado: " + nuevaConducta
                + ". Observación: " + obsDetalle);
    }


    public void eliminarPerro(int codigo) throws EntidadNoEncontradaException, OperacionInvalidaException {
        Perro p = buscarPorCodigo(codigo);
        if (p.isRetirado()) {
            throw new OperacionInvalidaException(
                    "No se puede eliminar un perro que ya fue adoptado.");
        }
        for (Solicitud solicitud : sistema.getSolicitudes())
            if (solicitud.getPerro().getCodigo() == codigo)
                throw new OperacionInvalidaException("No se puede eliminar un perro con solicitudes registradas.");
        if (!p.getHistorialEvaluaciones().isEmpty())
            throw new OperacionInvalidaException("No se puede eliminar un perro con historial de evaluaciones.");
        sistema.getPerros().remove(p);
    }

    public Perro buscarPorCodigo(int codigo) throws EntidadNoEncontradaException {
        Perro encontrado = AlgoritmosBusquedaOrdenamiento.busquedaBinariaPerroPorCodigo(
                sistema.getPerros(), codigo);
        if (encontrado != null) {
            return encontrado;
        }
        throw new EntidadNoEncontradaException("No existe un perro con el código " + codigo + ".");
    }

    public ArrayList<Perro> listarTodos() {
        return sistema.getPerros();
    }

    public ArrayList<Perro> listarDisponibles() {
        ArrayList<Perro> r = new ArrayList<>();
        for (Perro p : sistema.getPerros())
            if (!p.isRetirado() && p.getEstadoCaso().equalsIgnoreCase("Listo para evaluacion"))
                r.add(p);
        return r;
    }

    public ArrayList<Perro> listarConProblemasDeSalud() {
        ArrayList<Perro> r = new ArrayList<>();
        for (Perro p : sistema.getPerros())
            if (!p.isRetirado() && p.necesitaAtencionVeterinaria())
                r.add(p);
        AlgoritmosBusquedaOrdenamiento.ordenarPerrosPorPrioridadSaludInsercion(r);
        return r;
    }

    public ArrayList<Perro> listarConProblemasDeConducta() {
        ArrayList<Perro> r = new ArrayList<>();
        for (Perro p : sistema.getPerros())
            if (!p.isRetirado() && p.necesitaAtencionConducta())
                r.add(p);
        AlgoritmosBusquedaOrdenamiento.ordenarPerrosPorPrioridadConductaInsercion(r);
        return r;
    }

    public int contarControlesRecursivo(int codigoPerro) throws EntidadNoEncontradaException {
        return buscarPorCodigo(codigoPerro).contarControlesRecursivo();
    }


    public int totalPerros() {
        return sistema.getPerros().size();
    }

    private void validarNombre(String nombre) throws ValidacionException {
        if (nombre == null || nombre.trim().isEmpty())
            throw new ValidacionException("El nombre del perro es obligatorio.");
        if (!nombre.trim().matches("[a-zA-ZáéíóúÁÉÍÓÚñÑüÜ ]+"))
            throw new ValidacionException(
                    "El nombre del perro solo puede contener letras y espacios.");
    }

    private void validarEdad(int edad) throws ValidacionException {
        if (edad <= 0)
            throw new ValidacionException("La edad debe ser mayor a cero.");
    }

    private void validarCampoRequerido(String valor, String campo) throws ValidacionException {
        if (valor == null || valor.trim().isEmpty())
            throw new ValidacionException("El campo '" + campo + "' es obligatorio.");
    }

    private void verificarRolSalud(Usuario u) throws PermisoException {
        if (!(u instanceof Veterinario))
            throw new PermisoException(
                    "Solo el Veterinario puede modificar la salud de los animales.");
    }

    private void verificarRolConducta(Usuario u) throws PermisoException {
        if (!(u instanceof EspecialistaConducta))
            throw new PermisoException(
                    "Solo el Especialista en Conducta puede modificar la conducta de los animales.");
    }

    private void recalcularEstado(Perro p) {
        if (p.isRetirado())
            return;
        if (p.getSalud().equalsIgnoreCase("Delicada") || p.getConducta().equalsIgnoreCase("Agresiva") ||
                p.getSalud().equalsIgnoreCase("Regular") || p.getConducta().equalsIgnoreCase("Nerviosa")) {
            p.setEstadoCaso("En recuperacion");
        } else {
            p.setEstadoCaso("Listo para evaluacion");
        }
    }
}
