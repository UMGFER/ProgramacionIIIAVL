package modelo;

import java.util.*;

public class ArbolBinarioBusqueda {

    public Nodo raiz;
    public Nodo nodoDesbalanceado = null;
    public int ultimoFE = 0;
    public String tipoRotacion = "Ninguna";

    private int alturaNodo(Nodo n){
        return (n == null) ? 0 : n.altura;
    }

    private int factorEquilibrio(Nodo n){
        return (n == null) ? 0 : alturaNodo(n.izquierdo) - alturaNodo(n.derecho);
    }

    private Nodo rotacionDerecha(Nodo y){
        Nodo x = y.izquierdo;
        Nodo T2 = x.derecho;

        x.derecho = y;
        y.izquierdo = T2;

        y.altura = Math.max(alturaNodo(y.izquierdo), alturaNodo(y.derecho)) + 1;
        x.altura = Math.max(alturaNodo(x.izquierdo), alturaNodo(x.derecho)) + 1;

        return x;
    }

    private Nodo rotacionIzquierda(Nodo x){
        Nodo y = x.derecho;
        Nodo T2 = y.izquierdo;

        y.izquierdo = x;
        x.derecho = T2;

        x.altura = Math.max(alturaNodo(x.izquierdo), alturaNodo(x.derecho)) + 1;
        y.altura = Math.max(alturaNodo(y.izquierdo), alturaNodo(y.derecho)) + 1;

        return y;
    }

    // ===== INSERTAR (por ID de la canción) =====

    public Nodo insertar(Nodo nodo, Cancion cancion){

        if(nodo == null)
            return new Nodo(cancion);

        if(cancion.id < nodo.cancion.id)
            nodo.izquierdo = insertar(nodo.izquierdo, cancion);
        else if(cancion.id > nodo.cancion.id)
            nodo.derecho = insertar(nodo.derecho, cancion);
        else
            return nodo;

        nodo.altura = 1 + Math.max(alturaNodo(nodo.izquierdo), alturaNodo(nodo.derecho));

        int fe = factorEquilibrio(nodo);

        if(fe > 1 || fe < -1){
            nodoDesbalanceado = nodo;
            ultimoFE = fe;
        }

        // IZQ-IZQ (LL)
        if(fe > 1 && cancion.id < nodo.izquierdo.cancion.id){
            tipoRotacion = "LL (Rotación Derecha)";
            return rotacionDerecha(nodo);
        }

        // DER-DER (RR)
        if(fe < -1 && cancion.id > nodo.derecho.cancion.id){
            tipoRotacion = "RR (Rotación Izquierda)";
            return rotacionIzquierda(nodo);
        }

        // IZQ-DER (LR)
        if(fe > 1 && cancion.id > nodo.izquierdo.cancion.id){
            tipoRotacion = "LR (Izquierda-Derecha)";
            nodo.izquierdo = rotacionIzquierda(nodo.izquierdo);
            return rotacionDerecha(nodo);
        }

        // DER-IZQ (RL)
        if(fe < -1 && cancion.id < nodo.derecho.cancion.id){
            tipoRotacion = "RL (Derecha-Izquierda)";
            nodo.derecho = rotacionDerecha(nodo.derecho);
            return rotacionIzquierda(nodo);
        }

        return nodo;
    }

    public Nodo insertarAnimado(Nodo nodo, Cancion cancion){

        if(nodo == null){
            Nodo nuevo = new Nodo(cancion);
            nuevo.animado = true;
            return nuevo;
        }

        if(cancion.id < nodo.cancion.id)
            nodo.izquierdo = insertarAnimado(nodo.izquierdo, cancion);
        else if(cancion.id > nodo.cancion.id)
            nodo.derecho = insertarAnimado(nodo.derecho, cancion);
        else
            return nodo;

        nodo.altura = 1 + Math.max(alturaNodo(nodo.izquierdo), alturaNodo(nodo.derecho));

        int fe = factorEquilibrio(nodo);

        if(fe > 1 || fe < -1){
            nodoDesbalanceado = nodo;
            ultimoFE = fe;
        }

        if(fe > 1 && cancion.id < nodo.izquierdo.cancion.id){
            tipoRotacion = "LL (Rotación Derecha)";
            return rotacionDerecha(nodo);
        }

        if(fe < -1 && cancion.id > nodo.derecho.cancion.id){
            tipoRotacion = "RR (Rotación Izquierda)";
            return rotacionIzquierda(nodo);
        }

        if(fe > 1 && cancion.id > nodo.izquierdo.cancion.id){
            tipoRotacion = "LR (Izquierda-Derecha)";
            nodo.izquierdo = rotacionIzquierda(nodo.izquierdo);
            return rotacionDerecha(nodo);
        }

        if(fe < -1 && cancion.id < nodo.derecho.cancion.id){
            tipoRotacion = "RL (Derecha-Izquierda)";
            nodo.derecho = rotacionDerecha(nodo.derecho);
            return rotacionIzquierda(nodo);
        }

        return nodo;
    }

    // ===== ELIMINAR =====

    private Nodo nodoMinimo(Nodo nodo){
        Nodo actual = nodo;
        while(actual.izquierdo != null)
            actual = actual.izquierdo;
        return actual;
    }

    public Nodo eliminar(Nodo nodo, int id){

        if(nodo == null)
            return nodo;

        if(id < nodo.cancion.id){
            nodo.izquierdo = eliminar(nodo.izquierdo, id);
        } else if(id > nodo.cancion.id){
            nodo.derecho = eliminar(nodo.derecho, id);
        } else {
            if((nodo.izquierdo == null) || (nodo.derecho == null)){
                Nodo temp = (nodo.izquierdo != null) ? nodo.izquierdo : nodo.derecho;
                if(temp == null)
                    nodo = null;
                else
                    nodo = temp;
            } else {
                Nodo temp = nodoMinimo(nodo.derecho);
                nodo.cancion = temp.cancion;
                nodo.derecho = eliminar(nodo.derecho, temp.cancion.id);
            }
        }

        if(nodo == null)
            return nodo;

        nodo.altura = 1 + Math.max(alturaNodo(nodo.izquierdo), alturaNodo(nodo.derecho));

        int fe = factorEquilibrio(nodo);

        if(fe > 1 && factorEquilibrio(nodo.izquierdo) >= 0)
            return rotacionDerecha(nodo);

        if(fe > 1 && factorEquilibrio(nodo.izquierdo) < 0){
            nodo.izquierdo = rotacionIzquierda(nodo.izquierdo);
            return rotacionDerecha(nodo);
        }

        if(fe < -1 && factorEquilibrio(nodo.derecho) <= 0)
            return rotacionIzquierda(nodo);

        if(fe < -1 && factorEquilibrio(nodo.derecho) > 0){
            nodo.derecho = rotacionDerecha(nodo.derecho);
            return rotacionIzquierda(nodo);
        }

        return nodo;
    }

    // ===== BUSCAR POR ID =====

    public int buscar(Nodo nodo, int id, int nivel){

        if(nodo == null)
            return -1;

        if(nodo.cancion.id == id)
            return nivel;

        if(id < nodo.cancion.id)
            return buscar(nodo.izquierdo, id, nivel + 1);
        else
            return buscar(nodo.derecho, id, nivel + 1);
    }

    public Nodo obtenerNodo(Nodo nodo, int id){

        if(nodo == null)
            return null;

        if(nodo.cancion.id == id)
            return nodo;

        if(id < nodo.cancion.id)
            return obtenerNodo(nodo.izquierdo, id);
        else
            return obtenerNodo(nodo.derecho, id);
    }

    // ===== BUSCAR POR NOMBRE (in-order) =====

    public void buscarPorNombre(Nodo nodo, String nombre, int nivel, int[] nivelResultado, List<Nodo> resultado){

        if(nodo == null)
            return;

        buscarPorNombre(nodo.izquierdo, nombre, nivel + 1, nivelResultado, resultado);

        if(nodo.cancion.nombre.equalsIgnoreCase(nombre)){
            nivelResultado[0] = nivel;
            resultado.add(nodo);
        }

        buscarPorNombre(nodo.derecho, nombre, nivel + 1, nivelResultado, resultado);
    }

    // ===== RECORRIDOS =====

    public void preOrden(Nodo nodo, List<String> lista){
        if(nodo != null){
            lista.add(nodo.cancion.toString());
            preOrden(nodo.izquierdo, lista);
            preOrden(nodo.derecho, lista);
        }
    }

    public void inOrden(Nodo nodo, List<String> lista){
        if(nodo != null){
            inOrden(nodo.izquierdo, lista);
            lista.add(nodo.cancion.toString());
            inOrden(nodo.derecho, lista);
        }
    }

    public void postOrden(Nodo nodo, List<String> lista){
        if(nodo != null){
            postOrden(nodo.izquierdo, lista);
            postOrden(nodo.derecho, lista);
            lista.add(nodo.cancion.toString());
        }
    }

    public void preOrdenNodos(Nodo nodo, List<Nodo> lista){
        if(nodo != null){
            lista.add(nodo);
            preOrdenNodos(nodo.izquierdo, lista);
            preOrdenNodos(nodo.derecho, lista);
        }
    }

    public void inOrdenNodos(Nodo nodo, List<Nodo> lista){
        if(nodo != null){
            inOrdenNodos(nodo.izquierdo, lista);
            lista.add(nodo);
            inOrdenNodos(nodo.derecho, lista);
        }
    }

    public void postOrdenNodos(Nodo nodo, List<Nodo> lista){
        if(nodo != null){
            postOrdenNodos(nodo.izquierdo, lista);
            postOrdenNodos(nodo.derecho, lista);
            lista.add(nodo);
        }
    }

    // ===== UTILIDADES =====

    public int altura(Nodo nodo){
        if(nodo == null) return 0;
        return 1 + Math.max(altura(nodo.izquierdo), altura(nodo.derecho));
    }

    public int contarNodos(Nodo nodo){
        if(nodo == null) return 0;
        return 1 + contarNodos(nodo.izquierdo) + contarNodos(nodo.derecho);
    }

    public void guardarResultados(java.io.File archivo, String texto){
        try(java.io.PrintWriter pw = new java.io.PrintWriter(archivo)){
            pw.print(texto);
        } catch(Exception e){
            e.printStackTrace();
        }
    }
}
