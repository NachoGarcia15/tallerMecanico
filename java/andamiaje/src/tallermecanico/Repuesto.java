package tallermecanico;

// ++++ COMIENZO DE BLOQUE DE CÓDIGO GENERADO POR IA ++++
import java.util.ArrayList;
import java.util.Enumeration;
import java.util.List;

import static java.util.Collections.enumeration;

public class Repuesto {

	private static final List<Repuesto> instancias = new ArrayList<>(); // Repuesto.allInstances()

	private final String codigoReferencia;
	private final TipoRepuesto tipo;
	private final String nombre;
	private double precioUnitario;
	private int stock;
	private int stockMinimo;
	private final List<DetalleRepuesto> detalles = new ArrayList<>();

	public Repuesto(String codigoReferencia, TipoRepuesto tipo, String nombre,
					double precioUnitario, int stock, int stockMinimo) {
		// TODO (27) assert DatosRepuestoValidos: precioUnitario >= 0 and stock >= 0 and stockMinimo >= 0
		this.codigoReferencia = codigoReferencia;
		this.tipo = tipo;
		this.nombre = nombre;
		this.precioUnitario = precioUnitario;
		this.stock = stock;
		this.stockMinimo = stockMinimo;
		instancias.add(this);
		// TODO (26) assert CodigoReferenciaUnico: Repuesto.allInstances()->isUnique(r | r.codigoReferencia)
	}

	public String getCodigoReferencia() {
		return this.codigoReferencia;
	}

	public TipoRepuesto getTipo() {
		return this.tipo;
	}

	public String getNombre() {
		return this.nombre;
	}

	public double getPrecioUnitario() {
		return this.precioUnitario;
	}

	protected void setPrecioUnitario(double precio) {
		// TODO (27) assert DatosRepuestoValidos: precioUnitario >= 0 and stock >= 0 and stockMinimo >= 0
		this.precioUnitario = precio;
	}

	public int getStock() {
		return this.stock;
	}

	public int getStockMinimo() {
		return this.stockMinimo;
	}

	protected void setStockMinimo(int minimo) {
		// TODO (27) assert DatosRepuestoValidos: precioUnitario >= 0 and stock >= 0 and stockMinimo >= 0
		this.stockMinimo = minimo;
	}

	// Entrada de unidades al almacén
	public void reponerStock(int unidades) {
		// TODO (27) assert DatosRepuestoValidos: precioUnitario >= 0 and stock >= 0 and stockMinimo >= 0
		this.stock += unidades;
	}

	// Salida de unidades (la usa Reparacion.iniciar())
	protected void consumirStock(int unidades) {
		// TODO (27) assert DatosRepuestoValidos: precioUnitario >= 0 and stock >= 0 and stockMinimo >= 0
		this.stock -= unidades;
		// TODO (28) assert StockComprometidoNoSuperaDisponible: unidades de detalles con reparación pendiente y cita no cancelada <= stock
	}

	// Derivado: stock < stockMinimo
	public boolean isBajoMinimos() {
		return this.stock < this.stockMinimo;
	}

	public Enumeration<DetalleRepuesto> getDetalles() {
		return enumeration(this.detalles);
	}

	protected void addDetalle(DetalleRepuesto detalle) {
		this.detalles.add(detalle);
	}

	protected void removeDetalle(DetalleRepuesto detalle) {
		this.detalles.remove(detalle);
	}

}
// ++++ FIN DE BLOQUE DE CÓDIGO GENERADO POR IA ++++
