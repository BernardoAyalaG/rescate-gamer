package cl.duoc.rescategamer.model;

import java.time.Year;

/** Pedido de un juego físico o retro. */
public class JuegoFisico extends Pedido implements Garantizable {

    public static final String PREFIJO = "JF";
    public static final int ANIO_MINIMO = 1980;

    private Condicion condicion;
    private int anioLanzamiento;

    public JuegoFisico(String codigo, String nombreProducto, Plataforma plataforma, int precioBase,
                       Cliente cliente, Condicion condicion, int anioLanzamiento) {
        super(codigo, PREFIJO, nombreProducto, plataforma, precioBase, cliente);
        setCondicion(condicion);
        setAnioLanzamiento(anioLanzamiento);
    }

    @Override
    public int calcularPrecioFinal() {
        if (condicion == Condicion.USADO) {
            return aplicarPorcentaje(-20);
        }
        if (condicion == Condicion.RETRO) {
            return aplicarPorcentaje(15);
        }
        return getPrecioBase();
    }

    @Override
    public int mesesGarantia() {
        return condicion == Condicion.NUEVO ? 3 : 1;
    }

    @Override
    public String getTipo() {
        return "Juego físico/retro";
    }

    public Condicion getCondicion() {
        return condicion;
    }

    public final void setCondicion(Condicion condicion) {
        if (condicion == null) {
            throw new IllegalArgumentException("Debe seleccionar la condición del juego.");
        }
        this.condicion = condicion;
    }

    public int getAnioLanzamiento() {
        return anioLanzamiento;
    }

    public final void setAnioLanzamiento(int anioLanzamiento) {
        int anioActual = Year.now().getValue();
        if (anioLanzamiento < ANIO_MINIMO || anioLanzamiento > anioActual) {
            throw new IllegalArgumentException(
                    "El año de lanzamiento debe estar entre " + ANIO_MINIMO + " y " + anioActual + ".");
        }
        this.anioLanzamiento = anioLanzamiento;
    }
}
