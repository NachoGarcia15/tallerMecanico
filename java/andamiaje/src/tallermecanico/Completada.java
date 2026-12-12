package tallermecanico;

// ++++ COMIENZO DE BLOQUE DE CÓDIGO GENERADO POR IA ++++
// Autoría
//   IA: 100 %
//   La totalidad del código generado por IA ha sido revisado por Sergio

// Estado concreto: la cita está completada (estado final).
// No admite ninguna transición: todas fallan con el assert de EstadoCita
public class Completada extends EstadoCita {

	@Override
	public boolean estaCompletada() {
		return true;
	}

	@Override
	public String toString() {
		return "completada";
	}
}
// ++++ FIN DE BLOQUE DE CÓDIGO GENERADO POR IA ++++
