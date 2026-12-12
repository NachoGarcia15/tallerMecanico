package tallermecanico;

// ++++ COMIENZO DE BLOQUE DE CÓDIGO GENERADO POR IA ++++
public class Lavado extends Intervencion implements ComponenteLavado{

	//Patron de diseño decorador
	private static final double PRECIO_INTERIOR = 15.0;
	private static final double PRECIO_EXTERIOR = 12.0;
	private static final double PRECIO_AMBOS = 22.0;

	private ComponenteLavado servicioDecorado;
	//Patron de diseño decorador


	private final TipoLavado tipoLavado;

	public Lavado(String descripcion, Cita cita, TipoLavado tipoLavado) {
		super(descripcion, cita);
		//Patron de diseño decorador
		assert tipoLavado != null : "tipoLavado no puede ser null";
		this.servicioDecorado = this;
		//Patron de diseño decorador
		this.tipoLavado = tipoLavado;
	}

	public TipoLavado getTipoLavado() {
		return this.tipoLavado;
	}
// ++++ FIN DE BLOQUE DE CÓDIGO GENERADO POR IA ++++

	//Patron de diseño decorador
	@Override
	public double getCoste() {
		switch (this.tipoLavado) {
			case interior:
				return PRECIO_INTERIOR;
			case exterior:
				return PRECIO_EXTERIOR;
			case ambos:
				return PRECIO_AMBOS;
			default:
				return 0.0;
		}
	}

	protected void setServicioDecorado(ComponenteLavado servicioDecorado) {
		this.servicioDecorado = servicioDecorado;
	}

	public double getCosteTotal() {
		return this.servicioDecorado.getCoste();
	}

	public String getDescripcionTotal() {
		return this.servicioDecorado.getDescripcion();
	}
	//Patron de diseño decorador
}

