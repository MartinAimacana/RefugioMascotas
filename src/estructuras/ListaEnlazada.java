package estructuras;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.NoSuchElementException;

/**
 * Lista simplemente enlazada genérica implementada con nodos y punteros.
 * Se utiliza para almacenar historiales secuenciales (controles clínicos/conductuales
 * y movimientos de evaluación) con inserción O(1) al final y recorridos recursivos.
 */
public class ListaEnlazada<T> implements Iterable<T>, Serializable {
    private static final long serialVersionUID = 1L;

    private static class Nodo<T> implements Serializable {
        private static final long serialVersionUID = 1L;
        T dato;
        Nodo<T> siguiente;

        Nodo(T dato) {
            this.dato = dato;
            this.siguiente = null;
        }
    }

    private Nodo<T> cabeza;
    private Nodo<T> cola;
    private int tamano;

    public ListaEnlazada() {
        this.cabeza = null;
        this.cola = null;
        this.tamano = 0;
    }

    /** Inserta un elemento al final de la lista en tiempo O(1). */
    public void agregar(T dato) {
        Nodo<T> nuevo = new Nodo<>(dato);
        if (cabeza == null) {
            cabeza = nuevo;
            cola = nuevo;
        } else {
            cola.siguiente = nuevo;
            cola = nuevo;
        }
        tamano++;
    }

    /** Alias compatible con colecciones estándar. */
    public void add(T dato) {
        agregar(dato);
    }

    /** Inserta un elemento al inicio de la lista en tiempo O(1). */
    public void agregarAlInicio(T dato) {
        Nodo<T> nuevo = new Nodo<>(dato);
        if (cabeza == null) {
            cabeza = nuevo;
            cola = nuevo;
        } else {
            nuevo.siguiente = cabeza;
            cabeza = nuevo;
        }
        tamano++;
    }

    /** Obtiene el elemento en la posición indicada en tiempo O(n). */
    public T obtener(int indice) {
        if (indice < 0 || indice >= tamano) {
            throw new IndexOutOfBoundsException("Índice fuera de rango: " + indice);
        }
        Nodo<T> actual = cabeza;
        for (int i = 0; i < indice; i++) {
            actual = actual.siguiente;
        }
        return actual.dato;
    }

    public T get(int indice) {
        return obtener(indice);
    }

    public int tamano() {
        return tamano;
    }

    public int size() {
        return tamano;
    }

    public boolean estaVacia() {
        return tamano == 0;
    }

    public boolean isEmpty() {
        return tamano == 0;
    }

    public void limpiar() {
        cabeza = null;
        cola = null;
        tamano = 0;
    }

    /** Cuenta los nodos de la lista de forma recursiva en tiempo O(n). */
    public int contarRecursivo() {
        return contarDesde(cabeza);
    }

    private int contarDesde(Nodo<T> actual) {
        if (actual == null) {
            return 0;
        }
        return 1 + contarDesde(actual.siguiente);
    }

    /** Busca recursivamente si algún nodo contiene el texto indicado (ignorando mayúsculas). */
    public boolean contieneTextoRecursivo(String texto) {
        if (texto == null || texto.trim().isEmpty()) {
            return false;
        }
        return buscarTextoDesde(cabeza, texto.trim().toLowerCase());
    }

    private boolean buscarTextoDesde(Nodo<T> actual, String textoMin) {
        if (actual == null) {
            return false;
        }
        if (actual.dato != null && actual.dato.toString().toLowerCase().contains(textoMin)) {
            return true;
        }
        return buscarTextoDesde(actual.siguiente, textoMin);
    }

    /** Construye recursivamente el texto formateado de todos los nodos en orden. */
    public String formatearRecursivo(String prefijo, String separador) {
        StringBuilder sb = new StringBuilder();
        formatearDesde(cabeza, prefijo, separador, sb);
        return sb.toString();
    }

    private void formatearDesde(Nodo<T> actual, String prefijo, String separador, StringBuilder sb) {
        if (actual == null) {
            return;
        }
        sb.append(prefijo).append(actual.dato).append(separador);
        formatearDesde(actual.siguiente, prefijo, separador, sb);
    }

    public ArrayList<T> aLista() {
        ArrayList<T> copia = new ArrayList<>(tamano);
        for (T item : this) {
            copia.add(item);
        }
        return copia;
    }

    @Override
    public Iterator<T> iterator() {
        return new Iterator<T>() {
            private Nodo<T> actual = cabeza;

            @Override
            public boolean hasNext() {
                return actual != null;
            }

            @Override
            public T next() {
                if (actual == null) {
                    throw new NoSuchElementException();
                }
                T dato = actual.dato;
                actual = actual.siguiente;
                return dato;
            }
        };
    }
}
