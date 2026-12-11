package tallermecanico;

// //// COMIENZO DE BLOQUE DE CÓDIGO DE IA MODIFICADO ////
// Autoría
//   Sergio: 80 %
//   IA: 20 %
//   La totalidad del código generado por IA ha sido revisado por Sergio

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
		//(10) CapacidadPositiva
		assert capacidadPositiva(maxVehiculos) : "(10) La zona debe admitir al menos un vehículo";
		this.codigo = codigo;
		this.tipoAdmitido = tipoAdmitido;
		this.maxVehiculos = maxVehiculos;
		//(9) CodigoZonaUnico
		assert codigoZonaUnico(codigo) : "(9) Ya existe una zona de trabajo con ese código";
		instancias.add(this);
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
		//(10) CapacidadPositiva
		assert capacidadPositiva(maxVehiculos) : "(10) La zona debe admitir al menos un vehículo";
		this.maxVehiculos = maxVehiculos;
		//(11) NoSuperarCapacidadZona
		assert noSuperarCapacidadZona() : "(11) Hay más citas activas a la vez de las que admite la zona";
	}

	public Enumeration<Cita> getCitas() {
		return enumeration(this.citas);
	}

	protected void addCita(Cita cita) {
		this.citas.add(cita);
		//(11) NoSuperarCapacidadZona
		assert noSuperarCapacidadZona() : "(11) Hay más citas activas a la vez de las que admite la zona";
	}

	private static boolean capacidadPositiva(int maxVehiculos) {
		return maxVehiculos >= 1;
	}

	private static boolean codigoZonaUnico(String codigo){
		for(ZonaTrabajo z : instancias) {
			if (z.getCodigo().equals(codigo)) {return false;}
		}
		return true;
	}

	protected boolean noSuperarCapacidadZona() {
		List<Cita> activas = new ArrayList<>();
		for(Cita c : this.citas) { //Vemos que citas hay activas
			if (c.getEstado() == EstadoCita.programada || c.getEstado() == EstadoCita.enCurso) {
				activas.add(c);
			}
		}
		for(Cita c : activas) { //Vemos cuantas hay simultaneas para cada cita activa
			int citasSimultaneas = 0;
			for (Cita otra : activas) {
				if(otra.getInicio() <= c.getInicio() && c.getInicio() < otra.getFinEstimado()) { citasSimultaneas++;}
			}
			if(citasSimultaneas > this.getMaxVehiculos()) {return false;}
		}
		return true;
	}

}
// //// FIN DE BLOQUE DE CÓDIGO DE IA MODIFICADO ////
