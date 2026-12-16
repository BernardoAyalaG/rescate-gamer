package cl.duoc.rescategamer.model;

/** Tipo de dispositivo de un hardware/periférico (lista cerrada). */
public enum TipoDispositivo {
    CONTROL("Control"),
    TECLADO("Teclado"),
    AUDIFONOS("Audífonos"),
    CONSOLA("Consola"),
    OTRO("Otro");

    private final String etiqueta;

    TipoDispositivo(String etiqueta) {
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
