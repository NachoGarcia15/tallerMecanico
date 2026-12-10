public class Repuesto {

	private String codigoReferencia;
	private TipoRepuesto tipo;
	private String nombre;
	private float precioUnitario;
	private Integer stock;
	private Integer stockMinimo;
	private Boolean bajoMinimos;

	public TipoRepuesto getTipo() {
		return this.tipo;
	}

	public float getPrecioUnitario() {
		return this.precioUnitario;
	}

	/**
	 * 
	 * @param precio
	 */
	public void setPrecioUnitario(float precio) {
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
		if (stock == null || stockMinimo == null) {
			return false;
		}
		return stock < stockMinimo;
	}

}