package taller.modelo;

/** Error de validación con un mensaje pensado para el usuario. */
public class ErrorNegocio extends RuntimeException {
	public ErrorNegocio(String mensaje) {
		super(mensaje);
	}
}
