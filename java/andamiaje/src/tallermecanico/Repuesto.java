package tallermecanico;

import java.util.ArrayList;
import java.util.Enumeration;
import java.util.List;
import java.util.Objects;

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
		this.codigoReferencia = codigoReferencia;
		this.tipo = tipo;
		this.nombre = nombre;
		this.precioUnitario = precioUnitario;
		this.stock = stock;
		this.stockMinimo = stockMinimo;
		instancias.add(this);
		//(27) DatosRepuestoValidos
		assert precioUnitario >= 0 && stock >= 0 && stockMinimo >= 0
				: "(27) DatosRepuestoValidos: precioUnitario, stock y stockMinimo deben ser >= 0";
		//(26) CodigoReferenciaUnico
		assert codigoReferenciaUnico()
				: "(26) CodigoReferenciaUnico: ya existe un Repuesto con ese codigoReferencia";
	}

	private boolean codigoReferenciaUnico() {
		long coincidencias = instancias.stream()
				.filter(r -> Objects.equals(r.codigoReferencia, this.codigoReferencia))
				.count();
		return coincidencias == 1;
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
		//(27) DatosRepuestoValidos
		assert precio >= 0 && this.stock >= 0 && this.stockMinimo >= 0
				: "(27) DatosRepuestoValidos: precioUnitario, stock y stockMinimo deben ser >= 0";
		this.precioUnitario = precio;
	}

	public int getStock() {
		return this.stock;
	}

	public int getStockMinimo() {
		return this.stockMinimo;
	}

	protected void setStockMinimo(int minimo) {
		//(27) DatosRepuestoValidos
		assert this.precioUnitario >= 0 && this.stock >= 0 && minimo >= 0
				: "(27) DatosRepuestoValidos: precioUnitario, stock y stockMinimo deben ser >= 0";
		this.stockMinimo = minimo;
	}

	// Entrada de unidades al almacén
	public void reponerStock(int unidades) {
		//(27) DatosRepuestoValidos
		assert this.precioUnitario >= 0 && unidades >= 0 && this.stockMinimo >= 0
				: "(27) DatosRepuestoValidos: precioUnitario, stock y stockMinimo deben ser >= 0";
		this.stock += unidades;
	}

	public int getUnidadesComprometidas() {
		int total = 0;
		for (DetalleRepuesto d : this.detalles) {
			Reparacion rep = d.getReparacion();
			if (rep != null && rep.getEstado() == EstadoIntervencion.pendiente) {
				Cita cita = rep.getCita();
				if (cita != null && cita.getEstado() != EstadoCita.cancelada) {
					total += d.getCantidad();
				}
			}
		}
		return total;
	}

	// Salida de unidades (la usa Reparacion.iniciar())
    public void consumirStock(int unidades) {
		boolean yaEstabaBajoMinimos = isBajoMinimos();
		assert unidades >= 0 && this.precioUnitario >= 0 && this.stock >= 0 && this.stockMinimo >= 0
				: "(27) DatosRepuestoValidos: valores no válidos al consumir stock";
		assert this.stock - unidades >= 0
				: "(27) DatosRepuestoValidos: el stock no puede quedar negativo";
		assert getUnidadesComprometidas() <= (this.stock - unidades)
				: "(28) StockComprometidoNoSuperaDisponible: stock insuficiente frente a unidades comprometidas";
		this.stock -= unidades;
		if (!yaEstabaBajoMinimos && isBajoMinimos()) {
			notificarObservadores();
		}
	}

	// Derivado: stock < stockMinimo
	public boolean isBajoMinimos() {
		return this.stock < this.stockMinimo;
	}

	public boolean tieneStockSuficiente(int unidades) {
		if (unidades < 0) {
			return false;
		}
		return this.stock >= unidades && getUnidadesComprometidas() <= (this.stock - unidades);
	}

	public Enumeration<DetalleRepuesto> getDetalles() {
		return enumeration(this.detalles);
	}

	public boolean tieneDetallePara(Reparacion reparacion) {
		if (reparacion == null) {
			return false;
		}
		for (DetalleRepuesto d : this.detalles) {
			if (reparacion.equals(d.getReparacion())) {
				return true;
			}
		}
		return false;
	}

	protected void addDetalle(DetalleRepuesto detalle) {
		this.detalles.add(detalle);
	}

	protected void removeDetalle(DetalleRepuesto detalle) {
		this.detalles.remove(detalle);
	}

	private final List<ObservadorStock> observadores = new ArrayList<>();

	public void suscribir(ObservadorStock observador) {
		if (observador != null && !this.observadores.contains(observador)) {
			this.observadores.add(observador);
		}
	}

	public void desuscribir(ObservadorStock observador) {
		this.observadores.remove(observador);
	}

	protected void notificarObservadores() {
		for (ObservadorStock observador : new ArrayList<>(this.observadores)) {
			observador.actualizar(this);
		}
	}
}
