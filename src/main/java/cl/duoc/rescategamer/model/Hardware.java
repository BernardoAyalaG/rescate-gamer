package cl.duoc.rescategamer.model;

import java.util.List;

/** Pedido de un hardware o periférico. */
public class Hardware extends Pedido implements Garantizable {

    public static final String PREFIJO = "HW";
    public static final List<Integer> MESES_GARANTIA_VALIDOS = List.of(0, 6, 12, 18, 24);

    private TipoDispositivo tipoDispositivo;
    private int mesesGarantia;

    public Hardware(String codigo, String nombreProducto, Plataforma plataforma, int precioBase,
                    Cliente cliente, TipoDispositivo tipoDispositivo, int mesesGarantia) {
        super(codigo, PREFIJO, nombreProducto, plataforma, precioBase, cliente);
        setTipoDispositivo(tipoDispositivo);
        setMesesGarantia(mesesGarantia);
    }

    @Override
    public int calcularPrecioFinal() {
        int bloquesDeSeisMeses = mesesGarantia / 6;
        return aplicarPorcentaje(5 * bloquesDeSeisMeses);
    }

    @Override
    public int mesesGarantia() {
        return mesesGarantia;
    }

    @Override
    public String getTipo() {
        return "Hardware/periférico";
    }

    public TipoDispositivo getTipoDispositivo() {
        return tipoDispositivo;
    }

    public final void setTipoDispositivo(TipoDispositivo tipoDispositivo) {
        if (tipoDispositivo == null) {
            throw new IllegalArgumentException("Debe seleccionar el tipo de dispositivo.");
        }
        this.tipoDispositivo = tipoDispositivo;
    }

    public int getMesesGarantia() {
        return mesesGarantia;
    }

    public final void setMesesGarantia(int mesesGarantia) {
        if (!MESES_GARANTIA_VALIDOS.contains(mesesGarantia)) {
            throw new IllegalArgumentException("Los meses de garantía deben ser 0, 6, 12, 18 o 24.");
        }
        this.mesesGarantia = mesesGarantia;
    }
}
