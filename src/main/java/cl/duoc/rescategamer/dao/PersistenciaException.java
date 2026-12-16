package cl.duoc.rescategamer.dao;

/** Error propio de la capa de datos. Lleva un mensaje apto para mostrar al usuario. */
public class PersistenciaException extends Exception {

    public PersistenciaException(String mensaje) {
        super(mensaje);
    }

    public PersistenciaException(String mensaje, Throwable causa) {
        super(mensaje, causa);
    }
}
