package cl.duoc.rescategamer.model;

/** Contrato común de los pedidos que ofrecen garantía (no todos los tipos la tienen). */
public interface Garantizable {

    /** Meses de garantía que ofrece el producto. */
    int mesesGarantia();
}
