package cl.duoc.rescategamer.model;

/** Formato de una edición especial (lista cerrada). */
public enum FormatoEdicion {
    DIGITAL_DELUXE("Digital deluxe"),
    COLECCIONISTA("Coleccionista"),
    LIMITADA("Limitada");

    private final String etiqueta;

    FormatoEdicion(String etiqueta) {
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
