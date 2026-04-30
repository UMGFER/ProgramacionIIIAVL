package modelo;

public class Cancion {

    public int id;
    public String nombre;
    public double duracion;
    public String autor;
    public String album;

    public Cancion(int id, String nombre, double duracion, String autor, String album){
        this.id = id;
        this.nombre = nombre;
        this.duracion = duracion;
        this.autor = autor;
        this.album = album;
    }

    @Override
    public String toString(){
        return "ID:" + id + " | " + nombre + " | " + duracion + " min | " + autor + " | " + album;
    }
}
