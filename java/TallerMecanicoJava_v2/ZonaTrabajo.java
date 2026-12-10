import java.util.*;

public class ZonaTrabajo {

	Collection<Cita> citas;
	private String codigo;
	private TipoVehiculo tipoAdmitido;
	private Integer maxVehiculos;

	public String getCodigo() { return codigo; }

	public TipoVehiculo getTipoAdmitido() {
		return this.tipoAdmitido;
	}

	public Integer getMaxVehiculos() { return maxVehiculos; }

}