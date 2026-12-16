package cl.duoc.rescategamer.model;

/** Plataformas disponibles para un pedido (lista cerrada). */
public enum Plataforma {
    PC("PC"),
    PLAYSTATION("PlayStation"),
    XBOX("Xbox"),
    NINTENDO("Nintendo"),
    OTRA("Otra");

    private final String etiqueta;

    Plataforma(String etiqueta) {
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
