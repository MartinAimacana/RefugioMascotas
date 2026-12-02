package estructuras;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import modelo.Evaluacion;
import modelo.Perro;
import modelo.Seguimiento;

/**
 * Algoritmos de búsqueda (binaria) y ordenamiento (Quicksort e Inserción)
 * aplicados al dominio del refugio de mascotas.
 */
public final class AlgoritmosBusquedaOrdenamiento {

    private AlgoritmosBusquedaOrdenamiento() {
    }

    /**
     * Busca un perro por código usando búsqueda binaria.
     * La verificación previa cuesta O(n); si se ordena una copia, el coste medio es O(n log n).
     * Si la colección no está ordenada ascendentemente por código, trabaja sobre
     * una copia ordenada mediante Quicksort para garantizar el invariante.
     */
    public static Perro busquedaBinariaPerroPorCodigo(List<Perro> perros, int codigo) {
        if (perros == null || perros.isEmpty()) {
            return null;
        }
        List<Perro> lista = estaOrdenadaPorCodigoPerro(perros) ? perros : copiaOrdenadaPerros(perros);

        int inicio = 0;
        int fin = lista.size() - 1;
        while (inicio <= fin) {
            int medio = inicio + (fin - inicio) / 2;
            int codigoMedio = lista.get(medio).getCodigo();
            if (codigoMedio == codigo) {
                return lista.get(medio);
            }
            if (codigoMedio < codigo) {
                inicio = medio + 1;
            } else {
                fin = medio - 1;
            }
        }
        return null;
    }

    /**
     * Busca una evaluación por código usando búsqueda binaria.
     * La verificación previa cuesta O(n); si se ordena una copia, el coste medio es O(n log n).
     */
    public static Evaluacion busquedaBinariaEvaluacionPorCodigo(List<Evaluacion> evaluaciones, int codigo) {
        if (evaluaciones == null || evaluaciones.isEmpty()) {
            return null;
        }
        List<Evaluacion> lista = estaOrdenadaPorCodigoEvaluacion(evaluaciones)
                ? evaluaciones
                : copiaOrdenadaEvaluaciones(evaluaciones);

        int inicio = 0;
        int fin = lista.size() - 1;
        while (inicio <= fin) {
            int medio = inicio + (fin - inicio) / 2;
            int codigoMedio = lista.get(medio).getCodigo();
            if (codigoMedio == codigo) {
                return lista.get(medio);
            }
            if (codigoMedio < codigo) {
                inicio = medio + 1;
            } else {
                fin = medio - 1;
            }
        }
        return null;
    }

    /** Ordena evaluaciones por puntaje descendente (mayor compatibilidad primero) con Quicksort. */
    public static void ordenarEvaluacionesPorPuntajeDescQuicksort(List<Evaluacion> lista) {
        quicksort(lista, 0, lista.size() - 1, (a, b) -> {
            int cmp = Integer.compare(b.getPuntaje(), a.getPuntaje());
            return cmp != 0 ? cmp : Integer.compare(a.getCodigo(), b.getCodigo());
        });
    }

    /** Ordena perros por código ascendente con Quicksort. */
    public static void ordenarPerrosPorCodigoQuicksort(List<Perro> lista) {
        quicksort(lista, 0, lista.size() - 1, Comparator.comparingInt(Perro::getCodigo));
    }

    /** Ordena evaluaciones por código ascendente con Quicksort. */
    public static void ordenarEvaluacionesPorCodigoQuicksort(List<Evaluacion> lista) {
        quicksort(lista, 0, lista.size() - 1, Comparator.comparingInt(Evaluacion::getCodigo));
    }

    /** Ordena perros con problemas de salud poniendo "Delicada" primero mediante Inserción (estable). */
    public static void ordenarPerrosPorPrioridadSaludInsercion(List<Perro> lista) {
        ordenarPorInsercion(lista, (p1, p2) -> {
            int v1 = p1.getSalud().equalsIgnoreCase("Delicada") ? 2 : 1;
            int v2 = p2.getSalud().equalsIgnoreCase("Delicada") ? 2 : 1;
            return Integer.compare(v2, v1);
        });
    }

    /** Ordena perros con problemas de conducta poniendo "Agresiva" primero mediante Inserción (estable). */
    public static void ordenarPerrosPorPrioridadConductaInsercion(List<Perro> lista) {
        ordenarPorInsercion(lista, (p1, p2) -> {
            int v1 = p1.getConducta().equalsIgnoreCase("Agresiva") ? 2 : 1;
            int v2 = p2.getConducta().equalsIgnoreCase("Agresiva") ? 2 : 1;
            return Integer.compare(v2, v1);
        });
    }

    /** Ordena seguimientos por fecha programada ascendente mediante Inserción (estable). */
    public static void ordenarSeguimientosPorFechaInsercion(List<Seguimiento> lista) {
        ordenarPorInsercion(lista, Comparator.comparing(Seguimiento::getFechaProgramada));
    }

    public static <T> void quicksort(List<T> lista, int izq, int der, Comparator<T> comparador) {
        if (lista == null) return;
        while (izq < der) {
            int pivote = particionar(lista, izq, der, comparador);
            if (pivote - izq < der - pivote) {
                quicksort(lista, izq, pivote - 1, comparador);
                izq = pivote + 1;
            } else {
                quicksort(lista, pivote + 1, der, comparador);
                der = pivote - 1;
            }
        }
    }

    private static <T> int particionar(List<T> lista, int izq, int der, Comparator<T> comparador) {
        intercambiar(lista, izq + (der - izq) / 2, der);
        T pivote = lista.get(der);
        int i = izq - 1;
        for (int j = izq; j < der; j++) {
            if (comparador.compare(lista.get(j), pivote) <= 0) {
                i++;
                intercambiar(lista, i, j);
            }
        }
        intercambiar(lista, i + 1, der);
        return i + 1;
    }

    private static <T> void intercambiar(List<T> lista, int i, int j) {
        if (i != j) {
            T temp = lista.get(i);
            lista.set(i, lista.get(j));
            lista.set(j, temp);
        }
    }

    public static <T> void ordenarPorInsercion(List<T> lista, Comparator<T> comparador) {
        if (lista == null || lista.size() < 2) {
            return;
        }
        for (int i = 1; i < lista.size(); i++) {
            T actual = lista.get(i);
            int j = i - 1;
            while (j >= 0 && comparador.compare(lista.get(j), actual) > 0) {
                lista.set(j + 1, lista.get(j));
                j--;
            }
            lista.set(j + 1, actual);
        }
    }

    private static boolean estaOrdenadaPorCodigoPerro(List<Perro> perros) {
        for (int i = 1; i < perros.size(); i++) {
            if (perros.get(i - 1).getCodigo() > perros.get(i).getCodigo()) {
                return false;
            }
        }
        return true;
    }

    private static List<Perro> copiaOrdenadaPerros(List<Perro> perros) {
        List<Perro> copia = new ArrayList<>(perros);
        ordenarPerrosPorCodigoQuicksort(copia);
        return copia;
    }

    private static boolean estaOrdenadaPorCodigoEvaluacion(List<Evaluacion> evaluaciones) {
        for (int i = 1; i < evaluaciones.size(); i++) {
            if (evaluaciones.get(i - 1).getCodigo() > evaluaciones.get(i).getCodigo()) {
                return false;
            }
        }
        return true;
    }

    private static List<Evaluacion> copiaOrdenadaEvaluaciones(List<Evaluacion> evaluaciones) {
        List<Evaluacion> copia = new ArrayList<>(evaluaciones);
        ordenarEvaluacionesPorCodigoQuicksort(copia);
        return copia;
    }
}
