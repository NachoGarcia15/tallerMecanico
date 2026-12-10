package tallermecanico;

// ++++ COMIENZO DE BLOQUE DE CÓDIGO GENERADO POR IA ++++
/**
 * Asociación SupervisionIntervencion: en el diseño se ha hecho UNIDIRECCIONAL
 * (Intervencion -> Jefe). Ningún invariante ni operación necesita ir del jefe a
 * sus intervenciones, y el Tema 5 recomienda evitar la bidireccionalidad cuando
 * no es imprescindible.
 */
public class Jefe extends Empleado {

	public Jefe(String dni, String nombre, String apellidos, String telefono, String correoElectronico,
				int antiguedad, double salario) {
		super(dni, nombre, apellidos, telefono, correoElectronico, antiguedad, salario);
		comprobarInvariantes();
	}

}
// ++++ FIN DE BLOQUE DE CÓDIGO GENERADO POR IA ++++
