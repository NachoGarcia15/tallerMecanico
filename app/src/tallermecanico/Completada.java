package tallermecanico;

// Autoría
//   Sergio: 100 %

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
