package tallermecanico;

// ++++ COMIENZO DE BLOQUE DE CÓDIGO GENERADO POR IA ++++
// Autoría
//   José Luis: 75 %
//   IA: 25 %
//	 Assert de Reparacion, setSupervisor, y iniciar por José Luis

import java.util.ArrayList;
import java.util.Enumeration;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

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
		//(21) JefeObligatorioEnReparacionGrave
		assert (this.gravedad != GravedadAveria.grave || getSupervisor() != null)
				: "(21) una reparación grave requiere supervisor";
	}

	@Override
	public void setSupervisor(Jefe supervisor) {
		super.setSupervisor(supervisor);
		//(21) JefeObligatorioEnReparacionGrave
		assert (this.gravedad != GravedadAveria.grave || supervisor != null)
				: "(21) una reparación grave requiere supervisor";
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

	// ++++ FIN DE BLOQUE DE CÓDIGO GENERADO POR IA ++++

	@Override
	public void iniciar() {
		// Precondición stockSuficienteParaIniciar
		assert getEstado() == EstadoIntervencion.pendiente
				: "Pre stockSuficienteParaIniciar: estado debe ser pendiente";
		assert getCita().getEstado() == EstadoCita.enCurso
				: "Pre stockSuficienteParaIniciar: cita.estado debe ser enCurso";
		assert getMecanicos().hasMoreElements()
				: "Pre stockSuficienteParaIniciar: debe haber al menos un mecánico asignado";

		Map<Repuesto, Integer> stockAntes = new HashMap<>();
		for (DetalleRepuesto d : this.detalles) {
			Repuesto r = d.getRepuesto();
			assert d.getCantidad() <= r.getStock()
					: "Pre stockSuficienteParaIniciar: stock insuficiente para " + r.getNombre();
			stockAntes.put(r, r.getStock());
		}

		super.iniciar(); // primero pasa a enCurso: así sus detalles ya no cuentan como stock comprometido (28)
		for (DetalleRepuesto d : this.detalles) {
			d.getRepuesto().consumirStock(d.getCantidad());
		}

		// Postcondición reparacionIniciadaYStockActualizado
		assert getEstado() == EstadoIntervencion.enCurso
				: "Post reparacionIniciadaYStockActualizado: estado debe ser enCurso";
		for (DetalleRepuesto d : this.detalles) {
			Repuesto r = d.getRepuesto();
			assert r.getStock() == stockAntes.get(r) - d.getCantidad()
					: "Post reparacionIniciadaYStockActualizado: stock mal actualizado en " + r.getNombre();
		}
	}

}

