package cl.mjl.perritos.model;

import java.time.LocalDateTime;

public class Perrito {

    private int id;
    private String nombre;
    private String raza;
    private Genero genero;
    private int edad;
    private Tamano tamano;
    private boolean adoptado;
    private LocalDateTime fechaIngreso;

    public Perrito() {
    }

    public Perrito(int id, String nombre, String raza, Genero genero, int edad, Tamano tamano, boolean adoptado) {
        this.id = id;
        this.nombre = nombre;
        this.raza = raza;
        this.genero = genero;
        this.edad = edad;
        this.tamano = tamano;
        this.adoptado = adoptado;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }

    public String getRaza() { return raza; }
    public void setRaza(String raza) { this.raza = raza; }

    public Genero getGenero() { return genero; }
    public void setGenero(Genero genero) { this.genero = genero; }

    public int getEdad() { return edad; }
    public void setEdad(int edad) { this.edad = edad; }

    public Tamano getTamano() { return tamano; }
    public void setTamano(Tamano tamano) { this.tamano = tamano; }

    public boolean isAdoptado() { return adoptado; }
    public void setAdoptado(boolean adoptado) { this.adoptado = adoptado; }

    public LocalDateTime getFechaIngreso() { return fechaIngreso; }
    public void setFechaIngreso(LocalDateTime fechaIngreso) { this.fechaIngreso = fechaIngreso; }

    public String getEstadoTexto() {
        return adoptado ? "Adoptado" : "En adopción";
    }

    @Override
    public String toString() {
        return "Perrito{id=" + id + ", nombre='" + nombre + "', raza='" + raza + "', genero=" + genero
                + ", edad=" + edad + ", tamano=" + tamano + ", adoptado=" + adoptado + "}";
    }
}
