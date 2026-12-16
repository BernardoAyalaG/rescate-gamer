package cl.duoc.rescategamer.model;

public abstract class Pedido {

    public static final int PRECIO_MINIMO = 1_000;
    public static final int PRECIO_MAXIMO = 500_000;

    private final String codigo;
    private String nombreProducto;
    private Plataforma plataforma;
    private int precioBase;
    private EstadoPedido estado;
    private Cliente cliente;

    /**
     * @param prefijo prefijo del tipo (JF, HW o ED) que debe tener el código, con formato PREFIJO-0000
     */
    protected Pedido(String codigo, String prefijo, String nombreProducto,
                     Plataforma plataforma, int precioBase, Cliente cliente) {
        if (codigo == null || !codigo.matches(prefijo + "-\\d{4}")) {
            throw new IllegalArgumentException(
                    "El código debe tener el formato " + prefijo + "-0000 (prefijo, guion y 4 dígitos).");
        }
        this.codigo = codigo;
        setNombreProducto(nombreProducto);
        setPlataforma(plataforma);
        setPrecioBase(precioBase);
        setCliente(cliente);
        this.estado = EstadoPedido.SOLICITADO;
    }

    public abstract int calcularPrecioFinal();

    public abstract String getTipo();

    protected int aplicarPorcentaje(int porcentaje) {
        return aplicarPorcentaje(precioBase, porcentaje);
    }

    protected int aplicarPorcentaje(int monto, int porcentaje) {
        return (int) Math.round(monto * (100 + porcentaje) / 100.0);
    }

    public void avanzarEstado() {
        this.estado = estado.siguiente();
    }

    public String getCodigo() {
        return codigo;
    }

    public String getNombreProducto() {
        return nombreProducto;
    }

    public final void setNombreProducto(String nombreProducto) {
        if (nombreProducto == null || nombreProducto.isBlank()) {
            throw new IllegalArgumentException("El nombre del producto es obligatorio.");
        }
        this.nombreProducto = nombreProducto.trim();
    }

    public Plataforma getPlataforma() {
        return plataforma;
    }

    public final void setPlataforma(Plataforma plataforma) {
        if (plataforma == null) {
            throw new IllegalArgumentException("Debe seleccionar una plataforma.");
        }
        this.plataforma = plataforma;
    }

    public int getPrecioBase() {
        return precioBase;
    }

    public final void setPrecioBase(int precioBase) {
        if (precioBase < PRECIO_MINIMO || precioBase > PRECIO_MAXIMO) {
            throw new IllegalArgumentException("El precio base debe estar entre $1.000 y $500.000.");
        }
        this.precioBase = precioBase;
    }

    public EstadoPedido getEstado() {
        return estado;
    }

    public void setEstado(EstadoPedido estado) {
        if (estado == null) {
            throw new IllegalArgumentException("El estado es obligatorio.");
        }
        this.estado = estado;
    }

    public Cliente getCliente() {
        return cliente;
    }

    public final void setCliente(Cliente cliente) {
        if (cliente == null) {
            throw new IllegalArgumentException("El pedido debe estar asociado a un cliente.");
        }
        this.cliente = cliente;
    }

    @Override
    public String toString() {
        return codigo + " - " + nombreProducto + " (" + estado + ")";
    }
}
