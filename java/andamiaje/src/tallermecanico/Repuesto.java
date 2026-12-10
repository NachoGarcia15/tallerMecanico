package tallermecanico;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

// ++++ COMIENZO DE BLOQUE DE CÓDIGO GENERADO POR IA ++++
/**
 * Invariantes USE: CodigoReferenciaUnico, DatosRepuestoValidos,
 * StockComprometidoNoSuperaDisponible.
 *
 * DetalleRepuesto (clase asociación reificada): detalles [0..*].
 */
public class Repuesto {

	/** Equivalente a Repuesto.allInstances() de OCL (para CodigoReferenciaUnico). */
	private static final List<Repuesto> instancias = new ArrayList<>();

	private final String codigoReferencia;
	private final TipoRepuesto tipo;
	private final String nombre;
	private double precioUnitario;
	private int stock;
	private int stockMinimo;
	private final List<DetalleRepuesto> detalles = new ArrayList<>();

	public Repuesto(String codigoReferencia, TipoRepuesto tipo, String nombre,
					double precioUnitario, int stock, int stockMinimo) {
		this.codigoReferencia = codigoReferencia;
		this.tipo = tipo;
		this.nombre = nombre;
		this.precioUnitario = precioUnitario;
		this.stock = stock;
		this.stockMinimo = stockMinimo;
		instancias.add(this);
		comprobarInvariantes();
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

	/** No altera los detalles ya registrados: guardan su precioUnitarioAplicado. */
	public void setPrecioUnitario(double precio) {
		this.precioUnitario = precio;
		comprobarInvariantes();
	}

	public int getStock() {
		return this.stock;
	}

	public int getStockMinimo() {
		return this.stockMinimo;
	}

	public void setStockMinimo(int minimo) {
		this.stockMinimo = minimo;
		comprobarInvariantes();
	}

	/** Entrada de unidades al almacén. */
	public void reponerStock(int unidades) {
		this.stock += unidades;
		comprobarInvariantes();
	}

	/** Salida de unidades. Solo la invoca Reparacion.iniciar() (visibilidad de paquete). */
	void consumirStock(int unidades) {
		this.stock -= unidades;
		comprobarInvariantes();
	}

	/** Atributo derivado bajoMinimos = stock < stockMinimo. */
	public boolean isBajoMinimos() {
		return this.stock < this.stockMinimo;
	}

	public List<DetalleRepuesto> getDetalles() {
		return Collections.unmodifiableList(this.detalles);
	}

	/** Solo la invoca DetalleRepuesto (visibilidad de paquete). */
	void addDetalle(DetalleRepuesto detalle) {
		this.detalles.add(detalle);
	}

	/** Solo la invoca DetalleRepuesto (visibilidad de paquete). */
	void removeDetalle(DetalleRepuesto detalle) {
		this.detalles.remove(detalle);
	}

	void comprobarInvariantes() {
		// TODO assert: CodigoReferenciaUnico, DatosRepuestoValidos,
		//              StockComprometidoNoSuperaDisponible
	}

}
// ++++ FIN DE BLOQUE DE CÓDIGO GENERADO POR IA ++++
