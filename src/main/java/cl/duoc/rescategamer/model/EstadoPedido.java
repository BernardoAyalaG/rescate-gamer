package cl.duoc.rescategamer.model;

/** Estados del pedido, en el orden en que avanzan. Todo pedido se registra en SOLICITADO. */
public enum EstadoPedido {
    SOLICITADO("Solicitado"),
    EN_PREPARACION("En preparación"),
    LISTO_PARA_RETIRO("Listo para retiro"),
    ENTREGADO("Entregado");

    private final String etiqueta;

    EstadoPedido(String etiqueta) {
        this.etiqueta = etiqueta;
    }

    public String getEtiqueta() {
        return etiqueta;
    }

    public boolean esUltimo() {
        return this == values()[values().length - 1];
    }

    /** Devuelve el estado que sigue en el orden definido. */
    public EstadoPedido siguiente() {
        if (esUltimo()) {
            throw new IllegalStateException("El pedido ya está en el último estado (Entregado).");
        }
        return values()[ordinal() + 1];
    }

    @Override
    public String toString() {
        return etiqueta;
    }
}
