package cl.duoc.rescategamer.model;

/** Pedido de una edición especial (digital deluxe, coleccionista o limitada). */
public class EdicionEspecial extends Pedido {

    public static final String PREFIJO = "ED";
    public static final int UNIDADES_MINIMAS = 1;
    public static final int UNIDADES_MAXIMAS = 10_000;
    public static final int UMBRAL_EDICION_LIMITADA = 1_000;

    private FormatoEdicion formato;
    private int unidades;

    public EdicionEspecial(String codigo, String nombreProducto, Plataforma plataforma, int precioBase,
                           Cliente cliente, FormatoEdicion formato, int unidades) {
        super(codigo, PREFIJO, nombreProducto, plataforma, precioBase, cliente);
        setFormato(formato);
        setUnidades(unidades);
    }

    @Override
    public int calcularPrecioFinal() {
        int porcentaje = 20;
        if (unidades < UMBRAL_EDICION_LIMITADA) {
            porcentaje += 10;
        }
        return aplicarPorcentaje(porcentaje);
    }

    @Override
    public String getTipo() {
        return "Edición especial";
    }

    public FormatoEdicion getFormato() {
        return formato;
    }

    public final void setFormato(FormatoEdicion formato) {
        if (formato == null) {
            throw new IllegalArgumentException("Debe seleccionar el formato de la edición.");
        }
        this.formato = formato;
    }

    public int getUnidades() {
        return unidades;
    }

    public final void setUnidades(int unidades) {
        if (unidades < UNIDADES_MINIMAS || unidades > UNIDADES_MAXIMAS) {
            throw new IllegalArgumentException("Las unidades de la edición deben estar entre 1 y 10.000.");
        }
        this.unidades = unidades;
    }
}
