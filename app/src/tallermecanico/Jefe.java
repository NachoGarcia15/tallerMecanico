package tallermecanico;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

// SupervisionIntervencion es unidireccional (Intervencion -> Jefe)
public class Jefe extends Empleado implements ObservadorStock {

	private final List<String> alertasStock = new ArrayList<>();

	public Jefe(String dni, String nombre, String apellidos, String telefono, String correoElectronico,
				int antiguedad, double salario) {
		super(dni, nombre, apellidos, telefono, correoElectronico, antiguedad, salario);
	}

	// Bloque de código generado por IA

	@Override
	public void actualizar(Repuesto repuesto) {
		if (repuesto == null) {
			return;
		}
		String alerta = String.format(
				"[ALERTA RF6 - Jefe %s %s] Repuesto bajo mínimos: %s (%s) -> stock=%d, mínimo=%d",
				getNombre(), getApellidos(), repuesto.getNombre(), repuesto.getCodigoReferencia(),
				repuesto.getStock(), repuesto.getStockMinimo()
		);
		this.alertasStock.add(alerta);
		System.out.println(alerta);
	}

	public List<String> getAlertasStock() {
		return Collections.unmodifiableList(this.alertasStock);
	}

}
