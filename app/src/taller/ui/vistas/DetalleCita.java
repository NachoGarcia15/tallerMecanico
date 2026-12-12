package taller.ui.vistas;

import java.awt.BorderLayout;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import javax.swing.JComponent;
import javax.swing.JPanel;
import javax.swing.border.EmptyBorder;

import taller.modelo.ErrorNegocio;
import taller.modelo.Fechas;
import taller.modelo.Fmt;
import taller.modelo.Reglas;
import taller.modelo.Taller;
import taller.ui.Boton;
import taller.ui.Campo;
import taller.ui.Chip;
import taller.ui.Ctx;
import taller.ui.Desplegable;
import taller.ui.Dialogo;
import taller.ui.Disposicion;
import taller.ui.Etiqueta;
import taller.ui.FilaLista;
import taller.ui.Form;
import taller.ui.Iconos;
import taller.ui.Interruptor;
import taller.ui.LineaEstados;
import taller.ui.Tarjeta;
import taller.ui.Tema;
import taller.ui.TextoAjustado;
import taller.ui.Toasts;
import taller.ui.UI;
import taller.ui.Vista;
import tallermecanico.Cita;
import tallermecanico.DetalleRepuesto;
import tallermecanico.EstadoIntervencion;
import tallermecanico.Intervencion;
import tallermecanico.IntervencionMecanico;
import tallermecanico.Jefe;
import tallermecanico.Lavado;
import tallermecanico.Mecanico;
import tallermecanico.Reparacion;
import tallermecanico.Repuesto;
import tallermecanico.Revision;

/** RF28 · RF29 · RF31–RF39 · Detalle y gestión completa de una cita. */
public class DetalleCita extends Vista {

	private final String id;

	public DetalleCita(String id) {
		this.id = id;
	}

	@Override
	public String titulo() {
		return "Cita " + id;
	}

	@Override
	public String seccion() {
		return "citas";
	}

	@Override
	public boolean sigueValida() {
		return Comun.t().cita(id) != null;
	}

	@Override
	protected void construir() {
		Taller t = Comun.t();
		Cita c = t.cita(id);
		if (c == null) {
			return;
		}
		List<JComponent> acciones = new ArrayList<>();
		if (c.estaProgramada()) {
			Boton cancelar = Boton.secundario("Cancelar cita", "xCirculo");
			cancelar.alClic(() -> Dialogo.confirmar("¿Cancelar la cita " + id + "?",
					"La cita dejará de ocupar su zona y a sus mecánicos. Podrás reactivarla después con «Reprogramar» "
							+ "si las fechas siguen libres.",
					"Cancelar cita", true, () -> Ctx.servicio.cancelarCita(id)));
			Boton iniciar = Boton.primario("Iniciar cita", "play");
			iniciar.alClic(() -> Ctx.hacer(() -> Ctx.servicio.iniciarCita(id), "Cita " + id + " en curso"));
			acciones.add(cancelar);
			acciones.add(iniciar);
		} else if (c.estaEnCurso()) {
			Boton completar = Boton.primario("Completar cita", "checkCirculo");
			completar.alClic(() -> Ctx.hacer(() -> Ctx.servicio.completarCita(id), "Cita " + id + " completada"));
			acciones.add(completar);
		} else if (c.estaCompletada()) {
			if (c.getFactura() == null) {
				Boton emitir = Boton.primario("Emitir factura", "facturas");
				emitir.alClic(() -> VistaFacturas.dialogoEmitir(id));
				acciones.add(emitir);
			} else {
				Boton ver = Boton.primario("Ver factura " + c.getFactura().getNumero(), "documento");
				ver.alClic(() -> Ctx.nav.abrir(new DetalleFactura(c.getFactura().getNumero())));
				acciones.add(ver);
			}
		} else {
			Boton rep = Boton.primario("Reprogramar", "refrescar");
			rep.alClic(() -> Ctx.hacer(() -> Ctx.servicio.reprogramarCita(id), "Cita " + id + " reactivada"));
			acciones.add(rep);
		}
		String motivo = c.getMotivo() == null || c.getMotivo().isEmpty() ? "Sin motivo indicado" : c.getMotivo();
		JComponent cab = cabecera(motivo, "Cita " + id, acciones.toArray(new JComponent[0]));
		cuerpo.add(cab);

		// línea de estados (patrón State)
		int idx = c.estaProgramada() ? 0 : c.estaEnCurso() ? 1 : c.estaCompletada() ? 2 : 1;
		String[] notas = c.estaCancelada() ? new String[] { Fechas.corta(c.getInicio()), "No ocupa la zona" }
				: new String[] { "Entrada " + Fechas.corta(c.getInicio()), c.estaEnCurso() ? "En el taller" : null,
						"Salida " + Fechas.corta(c.getFinEstimado()) };
		cuerpo.add(new LineaEstados(id, idx, c.estaCancelada(), notas).vehiculo(c.getVehiculo().getTipo()));

		// datos principales
		Tarjeta veh = new Tarjeta().plana();
		veh.add(UI.fila(12, cuadroIcono(Iconos.deTipo(c.getVehiculo().getTipo()), Tema.Tono.INFO),
				UI.expandir(UI.pila(2, Etiqueta.de(c.getVehiculo().getMatricula(), Etiqueta.Estilo.SUBTITULO),
						Etiqueta.de(Taller.modelo(c.getVehiculo()) + ", " + c.getVehiculo().getAnio(), Etiqueta.Estilo.SEC)))));
		veh.add(UI.rejilla(2, 10, Comun.dato("Tipo", Taller.nombreTipo(c.getVehiculo().getTipo())),
				Comun.dato("Kilómetros", Fmt.km(c.getVehiculo().getKilometraje()))));
		veh.clicable(() -> Ctx.nav.abrir(new FichaVehiculo(c.getVehiculo().getMatricula())));
		Tarjeta cli = new Tarjeta().plana();
		var p = c.getVehiculo().getPropietario();
		cli.add(UI.fila(12, cuadroAvatar(Taller.iniciales(p)),
				UI.expandir(UI.pila(2, Etiqueta.de(Taller.nombre(p), Etiqueta.Estilo.SUBTITULO),
						Etiqueta.de(p.getDni(), Etiqueta.Estilo.SEC))),
				p.isMoroso() ? new Chip("Moroso", Tema.Tono.PELIGRO) : null));
		cli.add(UI.rejilla(2, 10, Comun.dato("Teléfono", p.getTelefono()),
				Comun.dato("Pendiente de pago", Fmt.eur(t.pendienteDe(p)))));
		cli.clicable(() -> Ctx.nav.abrir(new FichaCliente(p.getDni())));
		Tarjeta zon = new Tarjeta().plana();
		zon.add(UI.fila(12, cuadroIcono("zonas", Tema.Tono.VIOLETA),
				UI.expandir(UI.pila(2, Etiqueta.de(c.getZona().getCodigo(), Etiqueta.Estilo.SUBTITULO),
						Etiqueta.de(Taller.nombreTipo(c.getZona().getTipoAdmitido()) + ", "
								+ Fechas.duracion(c.getDuracionEstimada()), Etiqueta.Estilo.SEC)))));
		zon.add(UI.rejilla(2, 10, Comun.dato("Entrada", Fechas.corta(c.getInicio())),
				Comun.dato("Salida estimada", Fechas.corta(c.getFinEstimado()))));
		zon.clicable(() -> Ctx.nav.abrir(new VistaAgenda(c.getZona().getCodigo())));
		Tarjeta trio = new Tarjeta(new BorderLayout());
		trio.padding(6, 6, 6, 6).add(UI.rejilla(3, 4, veh, cli, zon));
		cuerpo.add(trio);

		// intervenciones
		boolean editable = !c.estaCompletada() && !c.estaCancelada();
		Boton anadir = Boton.secundario("Añadir intervención", "mas");
		anadir.alClic(() -> dialogoIntervencion(id));
		anadir.setVisible(editable);
		List<Intervencion> ints = t.intervencionesDe(c);
		cuerpo.add(titulo("Intervenciones · " + ints.size(), anadir));
		if (c.estaProgramada()) {
			cuerpo.add(nota("info", "Las intervenciones se podrán iniciar cuando la cita esté en curso. "
					+ "Ya puedes asignar mecánicos y reservar repuestos."));
		}
		for (Intervencion i : ints) {
			cuerpo.add(tarjetaIntervencion(c, i));
		}

		// costes
		cuerpo.add(resumen(c));
	}

	static JComponent cuadroIcono(String icono, Tema.Tono tono) {
		return new JComponent() {
			@Override
			public java.awt.Dimension getPreferredSize() {
				return new java.awt.Dimension(taller.ui.Silueta.deIcono(icono) != null ? 62 : 28, 42);
			}

			@Override
			protected void paintComponent(java.awt.Graphics g0) {
				java.awt.Graphics2D g = Tema.g2(g0);
				if (taller.ui.Silueta.deIcono(icono) != null) {
					taller.ui.Silueta.enCaja(g, taller.ui.Silueta.deIcono(icono), 0, 4, 60, 34, Tema.p().texto);
				} else {
					Iconos.pintar(g, icono, 0, 9, 24, Tema.p().textoSec);
				}
				g.dispose();
			}
		};
	}

	static JComponent cuadroAvatar(String ini) {
		return new JComponent() {
			@Override
			public java.awt.Dimension getPreferredSize() {
				return new java.awt.Dimension(42, 42);
			}

			@Override
			protected void paintComponent(java.awt.Graphics g0) {
				java.awt.Graphics2D g = Tema.g2(g0);
				taller.ui.Tabla.pintarAvatar(g, ini, 0, 0, 42);
				g.dispose();
			}
		};
	}

	static JComponent nota(String icono, String texto) {
		Tarjeta t = new Tarjeta(new BorderLayout(10, 0));
		t.padding(12, 14, 12, 14).fondo(() -> Tema.p().infoSuave);
		t.add(new JComponent() {
			@Override
			public java.awt.Dimension getPreferredSize() {
				return new java.awt.Dimension(18, 18);
			}

			@Override
			protected void paintComponent(java.awt.Graphics g0) {
				java.awt.Graphics2D g = Tema.g2(g0);
				Iconos.pintar(g, icono, 0, 0, 18, Tema.p().info);
				g.dispose();
			}
		}, BorderLayout.WEST);
		t.add(new TextoAjustado(texto, Tema.f(13f), () -> Tema.p().texto), BorderLayout.CENTER);
		return t;
	}

	// ------------------------------------------------------------------ intervención

	private JComponent tarjetaIntervencion(Cita c, Intervencion i) {
		Taller t = Comun.t();
		String iid = t.id(i);
		boolean citaCerrada = c.estaCompletada() || c.estaCancelada();
		Tarjeta tar = new Tarjeta(new Disposicion.Pila(14));
		Tema.Tono tono = i instanceof Revision ? Tema.Tono.INFO : i instanceof Reparacion ? Tema.Tono.ACENTO
				: Tema.Tono.VIOLETA;
		List<JComponent> acc = new ArrayList<>();
		if (!citaCerrada && i.getEstado() == EstadoIntervencion.pendiente) {
			Boton ini = Boton.suave("Iniciar", "play").pequeno();
			ini.alClic(() -> Ctx.hacer(() -> Ctx.servicio.iniciarIntervencion(iid), "Intervención " + iid + " en curso"));
			acc.add(ini);
		}
		if (!citaCerrada && i.getEstado() == EstadoIntervencion.enCurso) {
			Boton fin = Boton.suave("Finalizar", "check").pequeno();
			fin.alClic(() -> dialogoFinalizar(i));
			acc.add(fin);
		}
		JPanel cab = UI.fila(12, cuadroIcono(Iconos.deIntervencion(i), tono),
				UI.expandir(UI.pila(2, Etiqueta.de(Taller.tipo(i) + " " + iid, Etiqueta.Estilo.SUBTITULO),
						Etiqueta.de(i.getDescripcion() == null ? "" : i.getDescripcion(), Etiqueta.Estilo.SEC))),
				new Chip(Comun.chip(i)));
		for (JComponent a : acc) {
			cab.add(a);
		}
		tar.add(cab);

		if (i instanceof Revision r) {
			List<JComponent> datos = new ArrayList<>();
			datos.add(Comun.dato("Diagnóstico", r.getDiagnostico() == null || r.getDiagnostico().isEmpty()
					? "Pendiente de diagnóstico" : r.getDiagnostico()));
			datos.add(Comun.dato("Resultado", new Chip(r.isApto() ? "Apto" : "No apto",
					r.isApto() ? Tema.Tono.EXITO : Tema.Tono.PELIGRO)));
			List<Reparacion> der = Comun.lista(r.getReparacionesDerivadas());
			StringBuilder sb = new StringBuilder();
			for (Reparacion rr : der) {
				sb.append(sb.length() > 0 ? ", " : "").append(t.id(rr)).append(" (cita ").append(t.id(rr.getCita()))
						.append(")");
			}
			datos.add(Comun.dato("Reparaciones derivadas", der.isEmpty() ? "Ninguna" : sb.toString()));
			JPanel fila = UI.rejilla(3, 16, datos.toArray(new JComponent[0]));
			tar.add(fila);
			if (!c.estaCompletada()) {
				Boton ed = Boton.fantasma("Editar diagnóstico", "editar").pequeno();
				ed.alClic(() -> dialogoDiagnostico(r));
				tar.add(UI.fila(0, ed));
			}
		} else if (i instanceof Reparacion r) {
			Jefe sup = (Jefe) r.getSupervisor();
			Revision origen = r.getRevisionOrigen();
			tar.add(UI.rejilla(4, 16, Comun.dato("Avería", r.getAveria()),
					Comun.dato("Gravedad", new Chip(Taller.nombre(r.getGravedad()),
							switch (r.getGravedad()) {
								case leve -> Tema.Tono.EXITO;
								case media -> Tema.Tono.AVISO;
								case grave -> Tema.Tono.PELIGRO;
							})),
					Comun.dato("Supervisor", sup == null ? "Sin supervisor" : Taller.nombre(sup)),
					Comun.dato("Revisión de origen", origen == null ? "Ninguna"
							: t.id(origen) + " (cita " + t.id(origen.getCita()) + ")")));
			if (!c.estaCompletada()) {
				Boton bs = Boton.fantasma("Cambiar supervisor", "escudo").pequeno();
				bs.alClic(() -> dialogoSupervisor(r));
				Boton bo = Boton.fantasma("Vincular revisión", "enlace").pequeno();
				bo.alClic(() -> dialogoOrigen(r));
				tar.add(UI.fila(6, bs, bo));
			}
			tar.add(seccionRepuestos(c, r));
		} else if (i instanceof Lavado l) {
			List<String> extras = t.extrasDe(l);
			tar.add(UI.rejilla(3, 16, Comun.dato("Tipo", Taller.nombreTipo(l.getTipoLavado())),
					Comun.dato("Extras", extras.isEmpty() ? "Sin extras" : String.join(" + ", extras)),
					Comun.dato("Precio", Fmt.eur(l.getCosteTotal()) + " (" + l.getDescripcionTotal() + ")")));
		}
		tar.add(seccionMecanicos(c, i));
		return tar;
	}

	private JComponent seccionMecanicos(Cita c, Intervencion i) {
		Taller t = Comun.t();
		String iid = t.id(i);
		JPanel p = UI.pila(4);
		boolean puede = !c.estaCompletada() && !c.estaCancelada() && i.getEstado() != EstadoIntervencion.finalizada;
		Boton asignar = Boton.fantasma("Asignar mecánico", "mas").pequeno();
		asignar.alClic(() -> dialogoAsignar(i));
		asignar.setVisible(puede);
		p.add(UI.fila(8, UI.expandir(Etiqueta.de("Mecánicos", Etiqueta.Estilo.SUBTITULO)), asignar));
		List<IntervencionMecanico> as = t.asignacionesDe(i);
		if (as.isEmpty()) {
			p.add(Etiqueta.de("Sin mecánicos asignados. Hace falta al menos uno para iniciarla.", Etiqueta.Estilo.SEC));
		}
		for (IntervencionMecanico im : as) {
			Mecanico m = im.getMecanico();
			JPanel der = UI.fila(4);
			der.add(FilaLista.valor(Fmt.eur(im.getSubtotal()),
					Fmt.horas(im.getHorasTrabajadas()) + " × " + Fmt.eur(im.getTarifaHora()) + "/h"));
			if (!c.estaCompletada()) {
				Boton ed = Boton.icono("editar", "Editar horas, tarifa y tarea");
				ed.alClic(() -> dialogoEditarAsignacion(im));
				der.add(UI.espacio(8, 1));
				der.add(ed);
				if (i.getEstado() != EstadoIntervencion.finalizada) {
					Boton q = Boton.icono("basura", "Quitar de la intervención");
					q.alClic(() -> Dialogo.confirmar("¿Quitar a " + Taller.nombre(m) + "?",
							"Se eliminará su asignación a la intervención " + iid + ".", "Quitar", true,
							() -> Ctx.servicio.quitarMecanico(iid, m.getDni())));
					der.add(q);
				}
			}
			String tarea = im.getTareaRealizada() == null || im.getTareaRealizada().isEmpty() ? "Sin tarea indicada"
					: im.getTareaRealizada();
			FilaLista f = new FilaLista(Taller.iniciales(m), Taller.nombre(m),
					Taller.nombreTipo(m.getEspecialidad()) + " · " + tarea, der);
			p.add(f);
		}
		return p;
	}

	private JComponent seccionRepuestos(Cita c, Reparacion r) {
		Taller t = Comun.t();
		String rid = t.id(r);
		JPanel p = UI.pila(4);
		boolean editable = r.getEstado() == EstadoIntervencion.pendiente && !c.estaCompletada();
		Boton anadir = Boton.fantasma("Añadir repuesto", "mas").pequeno();
		anadir.alClic(() -> dialogoRepuesto(r));
		anadir.setVisible(editable && !c.estaCancelada());
		p.add(UI.fila(8, UI.expandir(Etiqueta.de("Repuestos", Etiqueta.Estilo.SUBTITULO)), anadir));
		List<DetalleRepuesto> ds = t.detallesDe(r);
		if (ds.isEmpty()) {
			p.add(Etiqueta.de("Sin repuestos.", Etiqueta.Estilo.SEC));
		}
		for (DetalleRepuesto d : ds) {
			Repuesto rep = d.getRepuesto();
			JPanel der = UI.fila(4);
			der.add(FilaLista.valor(Fmt.eur(d.getSubtotal()),
					d.getCantidad() + " × " + Fmt.eur(d.getPrecioUnitarioAplicado())));
			if (editable && !c.estaCancelada()) {
				Boton ed = Boton.icono("editar", "Cambiar cantidad");
				ed.alClic(() -> dialogoCantidad(r, d));
				Boton q = Boton.icono("basura", "Quitar repuesto");
				q.alClic(() -> Ctx.hacer(() -> Ctx.servicio.quitarRepuesto(rid, rep.getCodigoReferencia()),
						"Repuesto quitado"));
				der.add(UI.espacio(8, 1));
				der.add(ed);
				der.add(q);
			}
			String estado = r.getEstado() == EstadoIntervencion.pendiente ? "reservado" : "consumido del stock";
			FilaLista f = new FilaLista(rep.isBajoMinimos() ? "#AVISO:caja" : "@caja", rep.getNombre(),
					rep.getCodigoReferencia() + " · " + estado, der);
			f.alClic(() -> Ctx.nav.abrir(new FichaRepuesto(rep.getCodigoReferencia())));
			p.add(f);
		}
		return p;
	}

	private JComponent resumen(Cita c) {
		Taller t = Comun.t();
		Tarjeta tar = new Tarjeta(new Disposicion.Pila(10));
		tar.add(titulo(c.getFactura() == null ? "Coste provisional" : "Importes"));
		tar.add(linea("Mano de obra", Fmt.eur(t.manoObra(c)), false));
		tar.add(linea("Repuestos", Fmt.eur(t.importeRepuestos(c)), false));
		tar.add(linea("Lavados", Fmt.eur(t.importeLavados(c)), false));
		tar.add(linea("Base imponible", Fmt.eur(t.baseEstimada(c)), true));
		if (c.getFactura() != null) {
			var f = c.getFactura();
			tar.add(linea("Total facturado (IVA " + Fmt.num(f.getIva()) + " %)", Fmt.eur(f.getImporteTotal()), true));
			tar.add(linea("Pendiente de cobro", Fmt.eur(t.pendiente(f)), false));
		} else {
			tar.add(Etiqueta.de("Importe sin IVA. Se cerrará al emitir la factura cuando la cita esté completada.",
					Etiqueta.Estilo.PEQUENA));
		}
		return tar;
	}

	static JComponent linea(String a, String b, boolean fuerte) {
		JPanel f = UI.fila(8);
		f.add(UI.expandir(Etiqueta.de(a, fuerte ? Etiqueta.Estilo.DESTACADO : Etiqueta.Estilo.SEC)));
		f.add(Etiqueta.de(b, fuerte ? Etiqueta.Estilo.SUBTITULO : Etiqueta.Estilo.CUERPO));
		if (fuerte) {
			f.setBorder(new EmptyBorder(4, 0, 0, 0));
		}
		return f;
	}

	// ------------------------------------------------------------------ diálogos

	static void dialogoIntervencion(String citaId) {
		FormIntervencion form = new FormIntervencion();
		Dialogo d = Dialogo.nuevo("Añadir intervención",
				"Añade una revisión, una reparación o un lavado a la cita " + citaId + ".")
				.icono("mas", Tema.Tono.ACENTO).contenido(form.panel()).ancho(600).secundario("Cancelar")
				.primario("Añadir", "check", () -> {
					Ctx.servicio.anadirIntervencion(citaId, form.comando(citaId), form.tipoTexto());
					Toasts.exito(form.tipoTexto() + " añadida", "Cita " + citaId);
				});
		form.alCambiarTipo(d::relayout);
		d.mostrar();
	}

	static void dialogoAsignar(Intervencion i) {
		Taller t = Comun.t();
		String iid = t.id(i);
		List<Mecanico> ms = Reglas.mecanicosCompatibles(t, i);
		if (ms.isEmpty()) {
			Toasts.info("No hay mecánicos disponibles", "No queda ningún mecánico de "
					+ Taller.nombreTipo(i.getCita().getVehiculo().getTipo()).toLowerCase()
					+ " sin asignar a esta intervención (regla 22 del modelo).");
			return;
		}
		Desplegable<Mecanico> m = new Desplegable<>(ms, x -> {
			Cita otra = Reglas.solapeMecanico(t, x, i.getCita());
			Intervencion enc = t.intervencionEnCurso(x);
			String estado = otra != null ? " · ocupado con " + t.id(otra) : enc != null ? " · trabajando en " + t.id(enc) : "";
			return Taller.nombre(x) + " · " + Fmt.horas(t.horasDe(x)) + estado;
		});
		// se propone primero a quien esté libre
		for (Mecanico x : ms) {
			if (Reglas.solapeMecanico(t, x, i.getCita()) == null && t.intervencionEnCurso(x) == null) {
				m.setSelectedItem(x);
				break;
			}
		}
		Campo horas = new Campo("0", i.getEstado() == EstadoIntervencion.pendiente ? "0" : "1").sufijo("h");
		Campo tarifa = new Campo("35", "35").sufijo("€/h");
		Campo tarea = new Campo("Qué hará en esta intervención");
		JPanel cuerpo = UI.pila(14, Form.campo("Mecánico", m,
				"Solo aparecen los especialistas en " + Taller.nombreTipo(i.getCita().getVehiculo().getTipo()).toLowerCase()
						+ " (regla 22 del modelo)."),
				UI.rejilla(2, 14, Form.campo("Horas", horas), Form.campo("Tarifa por hora", tarifa)),
				Form.campo("Tarea", tarea));
		Dialogo.nuevo("Asignar mecánico", "Intervención " + iid + " · " + Taller.tipo(i)).icono("personal",
				Tema.Tono.ACENTO).contenido(cuerpo).ancho(540).secundario("Cancelar")
				.primario("Asignar", "check", () -> {
					Mecanico x = Form.eleccion(m, "un mecánico");
					Ctx.servicio.asignarMecanico(iid, x.getDni(), Form.decimal(horas, "Horas"),
							Form.decimal(tarifa, "Tarifa"), tarea.valor());
					Toasts.exito(Taller.nombre(x) + " asignado", "Intervención " + iid);
				}).mostrar();
	}

	static void dialogoEditarAsignacion(IntervencionMecanico im) {
		Taller t = Comun.t();
		String iid = t.id(im.getIntervencion());
		Campo horas = new Campo("Horas", Fmt.num(im.getHorasTrabajadas())).sufijo("h");
		Campo tarifa = new Campo("Tarifa", Fmt.num(im.getTarifaHora())).sufijo("€/h");
		Campo tarea = new Campo("Tarea", im.getTareaRealizada() == null ? "" : im.getTareaRealizada());
		JPanel cuerpo = UI.pila(14, UI.rejilla(2, 14, Form.campo("Horas trabajadas", horas),
				Form.campo("Tarifa por hora", tarifa)), Form.campo("Tarea realizada", tarea));
		Dialogo.nuevo("Editar asignación", Taller.nombre(im.getMecanico()) + " · intervención " + iid)
				.icono("editar", Tema.Tono.INFO).contenido(cuerpo).ancho(520).secundario("Cancelar")
				.primario("Guardar", "check", () -> {
					Ctx.servicio.editarAsignacion(iid, im.getMecanico().getDni(), Form.decimal(horas, "Horas"),
							Form.decimal(tarifa, "Tarifa"), tarea.valor());
					Toasts.exito("Asignación actualizada", null);
				}).mostrar();
	}

	static void dialogoFinalizar(Intervencion i) {
		Taller t = Comun.t();
		String iid = t.id(i);
		List<IntervencionMecanico> as = t.asignacionesDe(i);
		Map<String, Campo[]> campos = new LinkedHashMap<>();
		JPanel cuerpo = UI.pila(12);
		cuerpo.add(Form.nota("Confirma las horas que ha trabajado cada mecánico. Al finalizar"
				+ (i instanceof Reparacion ? " se descontarán del almacén los repuestos de la reparación." : " se cerrará la intervención.")));
		for (IntervencionMecanico im : as) {
			Campo h = new Campo("Horas", Fmt.num(im.getHorasTrabajadas())).sufijo("h");
			Campo tf = new Campo("Tarifa", Fmt.num(im.getTarifaHora())).sufijo("€/h");
			campos.put(im.getMecanico().getDni(), new Campo[] { h, tf });
			cuerpo.add(UI.fila(14, UI.expandir(UI.pila(2, Etiqueta.de(Taller.nombre(im.getMecanico()), Etiqueta.Estilo.DESTACADO),
					Etiqueta.de(im.getTareaRealizada() == null || im.getTareaRealizada().isEmpty() ? "Sin tarea indicada"
							: im.getTareaRealizada(), Etiqueta.Estilo.PEQUENA))),
					UI.anchoFijo(h, 120), UI.anchoFijo(tf, 120)));
		}
		Dialogo.nuevo("Finalizar intervención", Taller.tipo(i) + " " + iid).icono("checkCirculo", Tema.Tono.EXITO)
				.contenido(cuerpo).ancho(600).secundario("Cancelar").primario("Finalizar", "check", () -> {
					Map<String, double[]> ht = new LinkedHashMap<>();
					for (Map.Entry<String, Campo[]> e : campos.entrySet()) {
						ht.put(e.getKey(), new double[] { Form.decimal(e.getValue()[0], "Horas"),
								Form.decimal(e.getValue()[1], "Tarifa") });
					}
					Ctx.servicio.finalizarConHoras(iid, ht);
					Toasts.exito("Intervención " + iid + " finalizada", null);
				}).mostrar();
	}

	static void dialogoDiagnostico(Revision r) {
		String iid = Comun.t().id(r);
		Campo diag = new Campo("Diagnóstico", r.getDiagnostico() == null ? "" : r.getDiagnostico());
		Interruptor apto = new Interruptor(r.isApto());
		JPanel cuerpo = UI.pila(14, Form.campo("Diagnóstico", diag),
				UI.fila(10, apto, Etiqueta.de("El vehículo es apto", Etiqueta.Estilo.CUERPO)),
				Form.nota("Una revisión «no apta» puede originar reparaciones en citas posteriores del mismo vehículo."));
		Dialogo.nuevo("Diagnóstico de la revisión", "Revisión " + iid).icono("revision", Tema.Tono.INFO).contenido(cuerpo)
				.ancho(520).secundario("Cancelar").primario("Guardar", "check", () -> {
					Ctx.servicio.editarRevision(iid, diag.valor(), apto.activo());
					Toasts.exito("Revisión actualizada", null);
				}).mostrar();
	}

	static void dialogoSupervisor(Reparacion r) {
		Taller t = Comun.t();
		String iid = t.id(r);
		List<Jefe> js = new ArrayList<>();
		js.add(null);
		js.addAll(t.jefes());
		Desplegable<Jefe> d = new Desplegable<>(js, j -> j == null ? "Sin supervisor" : Taller.nombre(j));
		d.setSelectedItem(r.getSupervisor());
		Dialogo.nuevo("Jefe supervisor", "Reparación " + iid + " · gravedad " + Taller.nombre(r.getGravedad()).toLowerCase())
				.icono("escudo", Tema.Tono.INFO)
				.contenido(UI.pila(12, Form.campo("Supervisor", d),
						Form.nota("Las reparaciones graves deben tener siempre un jefe de taller supervisor.")))
				.ancho(480).secundario("Cancelar").primario("Guardar", "check", () -> {
					Jefe j = d.sel();
					Ctx.servicio.cambiarSupervisor(iid, j == null ? null : j.getDni());
					Toasts.exito("Supervisor actualizado", null);
				}).mostrar();
	}

	static void dialogoOrigen(Reparacion r) {
		Taller t = Comun.t();
		String iid = t.id(r);
		List<Revision> cand = new ArrayList<>();
		cand.add(null);
		cand.addAll(t.revisionesCandidatas(r));
		Desplegable<Revision> d = new Desplegable<>(cand, x -> x == null ? "Sin revisión de origen"
				: t.id(x) + " · cita " + t.id(x.getCita()) + " · " + Fechas.corta(x.getCita().getInicio()) + " · "
						+ (x.getDiagnostico() == null ? "" : x.getDiagnostico()));
		d.setSelectedItem(r.getRevisionOrigen());
		Dialogo.nuevo("Revisión de origen", "Vincula la reparación " + iid + " a la revisión que la detectó.")
				.icono("enlace", Tema.Tono.INFO)
				.contenido(UI.pila(12, Form.campo("Revisión", d), Form.nota(cand.size() == 1
						? "No hay revisiones «no aptas» de citas anteriores de este vehículo."
						: "Solo aparecen revisiones no aptas de citas anteriores del mismo vehículo (reglas 19 y 20).")))
				.ancho(560).secundario("Cancelar").primario("Guardar", "check", () -> {
					Revision x = d.sel();
					Ctx.servicio.vincularOrigen(iid, x == null ? null : t.id(x));
					Toasts.exito("Revisión de origen actualizada", null);
				}).mostrar();
	}

	static void dialogoRepuesto(Reparacion r) {
		Taller t = Comun.t();
		String iid = t.id(r);
		List<Repuesto> rs = new ArrayList<>();
		for (Repuesto x : t.repuestos()) {
			if (!x.tieneDetallePara(r)) {
				rs.add(x);
			}
		}
		if (rs.isEmpty()) {
			Toasts.info("No hay más repuestos", "Todos los repuestos del almacén ya están en esta reparación.");
			return;
		}
		Desplegable<Repuesto> d = new Desplegable<>(rs, x -> x.getNombre() + " · " + Fmt.eur(x.getPrecioUnitario())
				+ " · " + Reglas.disponibles(x) + " libres");
		d.iconos(x -> "caja");
		Campo cant = new Campo("1", "1").sufijo("ud.");
		Dialogo.nuevo("Añadir repuesto", "Reparación " + iid + ". Las unidades quedan reservadas hasta que se finalice.")
				.icono("caja", Tema.Tono.ACENTO)
				.contenido(UI.pila(14, Form.campo("Repuesto", d), UI.anchoFijo(Form.campo("Cantidad", cant), 180)))
				.ancho(540).secundario("Cancelar").primario("Añadir", "check", () -> {
					Repuesto x = Form.eleccion(d, "un repuesto");
					int n = Form.entero(cant, "Cantidad");
					Ctx.servicio.anadirRepuesto(iid, x.getCodigoReferencia(), n);
					Toasts.exito("Repuesto añadido", n + " × " + x.getNombre());
				}).mostrar();
	}

	static void dialogoCantidad(Reparacion r, DetalleRepuesto det) {
		String iid = Comun.t().id(r);
		Campo cant = new Campo("Cantidad", Integer.toString(det.getCantidad())).sufijo("ud.");
		Dialogo.nuevo("Cambiar cantidad", det.getRepuesto().getNombre() + " · reparación " + iid)
				.icono("caja", Tema.Tono.INFO).contenido(UI.anchoFijo(Form.campo("Unidades", cant), 200)).ancho(460)
				.secundario("Cancelar").primario("Guardar", "check", () -> {
					int n = Form.entero(cant, "Cantidad");
					if (n <= 0) {
						throw new ErrorNegocio("La cantidad debe ser mayor que 0 (regla 29 del modelo).");
					}
					Ctx.servicio.cambiarCantidad(iid, det.getRepuesto().getCodigoReferencia(), n);
					Toasts.exito("Cantidad actualizada", null);
				}).mostrar();
	}
}
