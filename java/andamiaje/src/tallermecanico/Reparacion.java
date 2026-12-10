package tallermecanico;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

// ++++ COMIENZO DE BLOQUE DE CÓDIGO GENERADO POR IA ++++
/**
 * Invariantes USE: JefeObligatorioEnReparacionGrave.
 * Operación con pre/post en USE: iniciar() (comprueba y descuenta stock).
 *
 * Asociaciones:
 *  - ReparacionesDerivadas: revisionOrigen [0..1]. setRevisionOrigen() mantiene
 *    la consistencia de los dos extremos.
 *  - DetalleRepuesto (clase asociación reificada): detalles [0..*].
 */
public class Reparacion extends Intervencion {

	private final String averia;
	private final GravedadAveria gravedad;
	private Revision revisionOrigen;
	private final List<DetalleRepuesto> detalles = new ArrayList<>();

	public Reparacion(String descripcion, Cita cita, String averia, GravedadAveria gravedad) {
		super(descripcion, cita);
		this.averia = averia;
		this.gravedad = gravedad;
		comprobarInvariantes();
		cita.comprobarInvariantes();
	}

	public String getAveria() {
		return this.averia;
	}

	public GravedadAveria getGravedad() {
		return this.gravedad;
	}

	public Revision getRevisionOrigen() {
		return this.revisionOrigen;
	}

	/** Enlaza (o desenlaza, con null) la revisión que originó esta reparación. */
	public void setRevisionOrigen(Revision revision) {
		Revision anterior = this.revisionOrigen;
		if (anterior != null) {
			anterior.removeReparacionDerivada(this);
		}
		this.revisionOrigen = revision;
		if (revision != null) {
			revision.addReparacionDerivada(this);
			revision.comprobarInvariantes();
		}
		if (anterior != null) {
			anterior.comprobarInvariantes();
		}
		comprobarInvariantes();
	}

	public List<DetalleRepuesto> getDetalles() {
		return Collections.unmodifiableList(this.detalles);
	}

	/** Rol "repuestos" del modelo USE (navegación a través de la clase asociación). */
	public List<Repuesto> getRepuestos() {
		List<Repuesto> resultado = new ArrayList<>();
		for (DetalleRepuesto d : this.detalles) {
			resultado.add(d.getRepuesto());
		}
		return Collections.unmodifiableList(resultado);
	}

	/** Solo la invoca DetalleRepuesto (visibilidad de paquete). */
	void addDetalle(DetalleRepuesto detalle) {
		this.detalles.add(detalle);
	}

	/** Solo la invoca DetalleRepuesto (visibilidad de paquete). */
	void removeDetalle(DetalleRepuesto detalle) {
		this.detalles.remove(detalle);
	}

	/**
	 * Redefine Intervencion.iniciar(): antes de pasar a enCurso descuenta del
	 * stock las unidades de cada repuesto (Reparacion::iniciar() en USE).
	 */
	@Override
	public void iniciar() {
		// TODO assert pre stockSuficienteParaIniciar
		for (DetalleRepuesto d : this.detalles) {
			d.getRepuesto().consumirStock(d.getCantidad());
		}
		super.iniciar();
		// TODO assert post reparacionIniciadaYStockActualizado
	}

	@Override
	void comprobarInvariantes() {
		super.comprobarInvariantes();
		// TODO assert: JefeObligatorioEnReparacionGrave
	}

	@Override
	protected void comprobarInvariantesAfectados() {
		super.comprobarInvariantesAfectados();
		for (Repuesto r : getRepuestos()) {
			r.comprobarInvariantes();
		}
	}

}
// ++++ FIN DE BLOQUE DE CÓDIGO GENERADO POR IA ++++
