package modelo;

public class Nodo {

    public Cancion cancion;
    public Nodo izquierdo;
    public Nodo derecho;

    public int altura;

    public boolean animado = false;
    public boolean resaltado = false;
    public boolean recorrido = false;

    public Nodo(Cancion cancion){
        this.cancion = cancion;
        izquierdo = null;
        derecho = null;
        altura = 1;
    }

    public static int getAltura(Nodo n){
        if(n == null)
            return 0;
        return n.altura;
    }

    public int getFactorEquilibrio(){
        return getAltura(this.izquierdo) - getAltura(this.derecho);
    }
}
