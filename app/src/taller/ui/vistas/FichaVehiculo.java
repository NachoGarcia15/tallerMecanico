package taller.ui.vistas;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

import taller.modelo.ErrorNegocio;
import taller.modelo.Fmt;
import taller.modelo.Taller;
import taller.ui.Boton;
import taller.ui.Campo;
import taller.ui.Chip;
import taller.ui.Ctx;
import taller.ui.Dialogo;
import taller.ui.Form;
import taller.ui.Iconos;
import taller.ui.Tabla;
import taller.ui.Tarjeta;
import taller.ui.Tema;
import taller.ui.Toasts;
import taller.ui.UI;
import taller.ui.Vista;
import tallermecanico.Cita;
import tallermecanico.Intervencion;
import tallermecanico.Vehiculo;

/** RF15 · RF16 · Ficha del vehículo con su historial. */
public class FichaVehiculo extends Vista {

	private final String matricula;

	public FichaVehiculo(String matricula) {
		this.matricula = matricula;
	}

	@Override
	public String titulo() {
		return matricula;
	}

	@Override
	public String seccion() {
		return "clientes";
	}

	@Override
	public boolean sigueValida() {
		return Comun.t().vehiculo(matricula) != null;
	}

	@Override
	protected void construir() {
		Taller t = Comun.t();
		Vehiculo v = t.vehiculo(matricula);
		if (v == null) {
			return;
		}
		Boton km = Boton.secundario("Actualizar kilómetros", "velocimetro");
		km.alClic(() -> dialogoKm(v));
		Boton hueco = Boton.secundario("Buscar hueco", "buscar");
		hueco.alClic(() -> VistaAgenda.dialogoHueco(null, v.getMatricula()));
		Boton cita = Boton.primario("Nueva cita", "calendarioMas");
		cita.alClic(() -> AsistenteCita.abrir(v.getMatricula(), null, null));
		cuerpo.add(cabecera(v.getMatricula(), Taller.modelo(v) + " · " + Taller.nombreTipo(v.getTipo()), km, hueco, cita));

		Tarjeta datos = new Tarjeta();
		Cita enCurso = t.citaEnCurso(v);
		datos.add(UI.fila(12, DetalleCita.cuadroIcono(Iconos.deTipo(v.getTipo()), Tema.Tono.INFO),
				UI.expandir(UI.pila(2, taller.ui.Etiqueta.de(Taller.modelo(v), taller.ui.Etiqueta.Estilo.SUBTITULO),
						taller.ui.Etiqueta.de("Año " + v.getAnio(), taller.ui.Etiqueta.Estilo.SEC))),
				enCurso != null ? new Chip("En el taller · " + t.id(enCurso), Tema.Tono.ACENTO) : null));
		datos.add(UI.rejilla(4, 16, Comun.dato("Matrícula", v.getMatricula()),
				Comun.dato("Tipo", Taller.nombreTipo(v.getTipo())), Comun.dato("Kilometraje", Fmt.km(v.getKilometraje())),
				Comun.dato("Citas", Integer.toString(t.citasDe(v).size()))));
		Tarjeta prop = new Tarjeta();
		var p = v.getPropietario();
		prop.add(titulo("Propietario"));
		prop.add(UI.fila(12, DetalleCita.cuadroAvatar(Taller.iniciales(p)),
				UI.expandir(UI.pila(2, taller.ui.Etiqueta.de(Taller.nombre(p), taller.ui.Etiqueta.Estilo.SUBTITULO),
						taller.ui.Etiqueta.de(p.getTelefono() + " · " + p.getDni(), taller.ui.Etiqueta.Estilo.SEC)))));
		prop.clicable(() -> Ctx.nav.abrir(new FichaCliente(p.getDni())));
		cuerpo.add(UI.rejilla(2, 18, datos, prop));

		List<Cita> citas = new ArrayList<>(t.citasDe(v));
		citas.sort(Comparator.comparingInt(Cita::getInicio).reversed());
		Tabla<Cita> tabla = new Tabla<Cita>()
				.col("Cita", 0, Tabla.Tipo.DOBLE, x -> new String[] { t.id(x),
						x.getMotivo() == null || x.getMotivo().isEmpty() ? "Sin motivo" : x.getMotivo() })
				.col("Intervenciones", 0, Tabla.Tipo.TEXTO, x -> {
					StringBuilder sb = new StringBuilder();
					for (Intervencion i : t.intervencionesDe(x)) {
						sb.append(sb.length() > 0 ? ", " : "").append(Taller.tipo(i));
					}
					return sb.toString();
				})
				.col("Zona", 130, Tabla.Tipo.TEXTO, x -> x.getZona().getCodigo())
				.col("Fechas", 200, Tabla.Tipo.TEXTO, Comun::rango)
				.col("Estado", 130, Tabla.Tipo.CHIP, Comun::chip)
				.col("Importe", 120, Tabla.Tipo.MONEDA, x -> x.getFactura() != null ? x.getFactura().getImporteTotal()
						: t.baseEstimada(x))
				.alClic(x -> Ctx.nav.abrir(new DetalleCita(t.id(x))))
				.vacio("Sin historial", "Este vehículo todavía no ha tenido citas.");
		tabla.datos(citas);
		cuerpo.add(titulo("Historial del vehículo"));
		cuerpo.add(enTarjeta(tabla));
	}

	/** RF16 · Actualizar el kilometraje (nunca hacia atrás). */
	static void dialogoKm(Vehiculo v) {
		Campo km = new Campo("Kilómetros", Integer.toString(v.getKilometraje())).sufijo("km");
		Dialogo.nuevo("Actualizar kilómetros", v.getMatricula() + " · ahora " + Fmt.km(v.getKilometraje()))
				.icono("velocimetro", Tema.Tono.INFO)
				.contenido(UI.pila(12, UI.anchoFijo(Form.campo("Kilometraje actual", km), 240),
						Form.nota("El cuentakilómetros nunca retrocede: el nuevo valor no puede ser menor.")))
				.ancho(460).secundario("Cancelar").primario("Guardar", "check", () -> {
					int n = Form.entero(km, "Kilómetros");
					if (n < 0) {
						throw new ErrorNegocio("Los kilómetros no pueden ser negativos.");
					}
					Ctx.servicio.actualizarKm(v.getMatricula(), n);
					Toasts.exito("Kilometraje actualizado", Fmt.km(n));
				}).mostrar();
	}
}
