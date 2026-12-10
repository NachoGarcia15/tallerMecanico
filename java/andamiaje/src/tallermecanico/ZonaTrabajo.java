package tallermecanico;

// ++++ COMIENZO DE BLOQUE DE CÓDIGO GENERADO POR IA ++++
import java.util.ArrayList;
import java.util.Enumeration;
import java.util.List;

import static java.util.Collections.enumeration;

public class ZonaTrabajo {

	private static final List<ZonaTrabajo> instancias = new ArrayList<>(); // ZonaTrabajo.allInstances()

	private final String codigo;
	private final TipoVehiculo tipoAdmitido;
	private int maxVehiculos;
	private final List<Cita> citas = new ArrayList<>();

	public ZonaTrabajo(String codigo, TipoVehiculo tipoAdmitido, int maxVehiculos) {
		assert capacidadPositiva(maxVehiculos) : "ZonaTrabajo::CapacidadPositiva";
		this.codigo = codigo;
		this.tipoAdmitido = tipoAdmitido;
		this.maxVehiculos = maxVehiculos;
		instancias.add(this);
		// TODO (9) assert CodigoZonaUnico: ZonaTrabajo.allInstances()->isUnique(z | z.codigo)
	}

	public String getCodigo() {
		return this.codigo;
	}

	public TipoVehiculo getTipoAdmitido() {
		return this.tipoAdmitido;
	}

	public int getMaxVehiculos() {
		return this.maxVehiculos;
	}

	protected void setMaxVehiculos(int maxVehiculos) {
		assert capacidadPositiva(maxVehiculos) : "ZonaTrabajo::CapacidadPositiva";
		this.maxVehiculos = maxVehiculos;
		// TODO (11) assert NoSuperarCapacidadZona: en ningún instante hay más de maxVehiculos citas activas a la vez
	}

	public Enumeration<Cita> getCitas() {
		return enumeration(this.citas);
	}

	protected void addCita(Cita cita) {
		this.citas.add(cita);
		// TODO (11) assert NoSuperarCapacidadZona: en ningún instante hay más de maxVehiculos citas activas a la vez
	}

	private static boolean capacidadPositiva(int maxVehiculos) {
		return maxVehiculos >= 1;
	}

}
// ++++ FIN DE BLOQUE DE CÓDIGO GENERADO POR IA ++++
