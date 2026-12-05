package cl.mjl.perritos.model;

public enum Genero {
    MACHO("Macho"),
    HEMBRA("Hembra");

    private final String etiqueta;

    Genero(String etiqueta) {
        this.etiqueta = etiqueta;
    }

    public String getEtiqueta() {
        return etiqueta;
    }

    @Override
    public String toString() {
        return etiqueta;
    }
}
