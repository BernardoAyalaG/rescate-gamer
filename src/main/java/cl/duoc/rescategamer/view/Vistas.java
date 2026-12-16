package cl.duoc.rescategamer.view;

public final class Vistas {

    public static final String PRINCIPAL = "/cl/duoc/rescategamer/view/main-view.fxml";
    public static final String FORMULARIO_PEDIDO = "/cl/duoc/rescategamer/view/pedido-form.fxml";
    private static final String HOJA_ESTILOS = "/cl/duoc/rescategamer/view/estilos.css";

    private Vistas() {
    }

    public static String hojaDeEstilos() {
        return Vistas.class.getResource(HOJA_ESTILOS).toExternalForm();
    }
}
