package tallermecanico;

// ++++ COMIENZO DE BLOQUE DE CÓDIGO GENERADO POR IA ++++
import java.util.ArrayList;
import java.util.Enumeration;
import java.util.List;

import static java.util.Collections.enumeration;

public class Reparacion extends Intervencion {

	private final String averia;
	private final GravedadAveria gravedad;
	private Revision revisionOrigen;
	private final List<DetalleRepuesto> detalles = new ArrayList<>();

	public Reparacion(String descripcion, Cita cita, String averia, GravedadAveria gravedad, Jefe supervisor) {
		super(descripcion, cita);
		this.averia = averia;
		this.gravedad = gravedad;
		setSupervisor(supervisor);
		// TODO (21) assert JefeObligatorioEnReparacionGrave: gravedad = grave implies supervisor.isDefined()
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

	// Enlaza (o desenlaza, con null) la revisión que originó esta reparación
	public void setRevisionOrigen(Revision revision) {
		if (this.revisionOrigen != null) {
			this.revisionOrigen.removeReparacionDerivada(this);
		}
		this.revisionOrigen = revision;
		if (revision != null) {
			revision.addReparacionDerivada(this);
		}
	}

	public Enumeration<DetalleRepuesto> getDetalles() {
		return enumeration(this.detalles);
	}

	// Rol "repuestos" de USE, navegando a través de la clase asociación
	public Enumeration<Repuesto> getRepuestos() {
		List<Repuesto> resultado = new ArrayList<>();
		for (DetalleRepuesto d : this.detalles) {
			resultado.add(d.getRepuesto());
		}
		return enumeration(resultado);
	}

	protected void addDetalle(DetalleRepuesto detalle) {
		this.detalles.add(detalle);
	}

	protected void removeDetalle(DetalleRepuesto detalle) {
		this.detalles.remove(detalle);
	}

	@Override
	public void iniciar() {
		// TODO (pre) assert stockSuficienteParaIniciar: estado = pendiente and cita.estado = enCurso and mecanicos->notEmpty() and detalles->forAll(cantidad <= repuesto.stock)
		super.iniciar(); // primero pasa a enCurso: así sus detalles ya no cuentan como stock comprometido (28)
		for (DetalleRepuesto d : this.detalles) {
			d.getRepuesto().consumirStock(d.getCantidad());
		}
		// TODO (post) assert reparacionIniciadaYStockActualizado: estado = enCurso and detalles->forAll(repuesto.stock = repuesto.stock@pre - cantidad)
	}

}
// ++++ FIN DE BLOQUE DE CÓDIGO GENERADO POR IA ++++
