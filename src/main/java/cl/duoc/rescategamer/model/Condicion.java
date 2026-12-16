package cl.duoc.rescategamer.model;

public enum Condicion {
    NUEVO("Nuevo"),
    USADO("Usado"),
    RETRO("Retro");

    private final String etiqueta;

    Condicion(String etiqueta) {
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
