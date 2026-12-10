public class Repuesto {

	private String codigoReferencia;
	private TipoRepuesto tipo;
	private String nombre;
	private Real precioUnitario;
	private Integer stock;
	private Integer stockMinimo;
	private Boolean bajoMinimos;

	public TipoRepuesto getTipo() {
		return this.tipo;
	}

	public Real getPrecioUnitario() {
		return this.precioUnitario;
	}

	/**
	 * 
	 * @param precio
	 */
	public void setPrecioUnitario(Real precio) {
		this.precioUnitario = precio;
	}

	public Integer getStock() {
		return this.stock;
	}

	/**
	 * 
	 * @param minimo
	 */
	public void setStockMinimo(Integer minimo) {
		this.stockMinimo = minimo;
	}

	public Boolean isBajoMinimos() {
		// TODO - implement Repuesto.isBajoMinimos
		throw new UnsupportedOperationException();
	}

}