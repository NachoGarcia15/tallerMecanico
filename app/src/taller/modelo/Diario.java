package taller.modelo;

import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.util.ArrayList;
import java.util.List;

/**
 * Diario de operaciones (persistencia). Cada acción confirmada se añade como una
 * línea; al arrancar se reproducen todas sobre el dominio para reconstruir el
 * estado. Así se reutilizan las mismas reglas del modelo y no hace falta
 * serializar los objetos del dominio.
 */
public final class Diario {

	private static final String CABECERA = "#TALLER-DIARIO v1";
	private final Path fichero;

	public Diario(Path fichero) {
		this.fichero = fichero;
	}

	public Path getFichero() {
		return fichero;
	}

	public boolean existe() {
		return Files.exists(fichero);
	}

	public List<Entrada> cargar() throws IOException {
		List<Entrada> res = new ArrayList<>();
		if (!Files.exists(fichero)) {
			return res;
		}
		for (String linea : Files.readAllLines(fichero, StandardCharsets.UTF_8)) {
			if (linea.isBlank() || linea.startsWith("#")) {
				continue;
			}
			res.add(decodificar(linea));
		}
		return res;
	}

	public void anexar(Entrada e) {
		try {
			crearSiFalta();
			try (BufferedWriter w = Files.newBufferedWriter(fichero, StandardCharsets.UTF_8,
					StandardOpenOption.CREATE, StandardOpenOption.APPEND)) {
				w.write(codificar(e));
				w.newLine();
			}
		} catch (IOException ex) {
			throw new ErrorNegocio("No se pudo guardar en disco: " + ex.getMessage());
		}
	}

	public void reescribir(List<Entrada> entradas) {
		try {
			Files.createDirectories(fichero.toAbsolutePath().getParent());
			List<String> lineas = new ArrayList<>();
			lineas.add(CABECERA);
			for (Entrada e : entradas) {
				lineas.add(codificar(e));
			}
			Files.write(fichero, lineas, StandardCharsets.UTF_8);
		} catch (IOException ex) {
			throw new ErrorNegocio("No se pudo guardar en disco: " + ex.getMessage());
		}
	}

	public void borrar() {
		try {
			Files.deleteIfExists(fichero);
		} catch (IOException ex) {
			throw new ErrorNegocio("No se pudo borrar el diario: " + ex.getMessage());
		}
	}

	private void crearSiFalta() throws IOException {
		if (!Files.exists(fichero)) {
			Files.createDirectories(fichero.toAbsolutePath().getParent());
			Files.write(fichero, List.of(CABECERA), StandardCharsets.UTF_8);
		}
	}

	// ---------- formato de línea ----------

	static String codificar(Entrada e) {
		List<String> campos = new ArrayList<>();
		campos.add(Long.toString(e.instante()));
		campos.add(Integer.toString(e.dia()));
		campos.add(e.descripcion());
		campos.add(e.categoria());
		campos.add(Integer.toString(e.comandos().size()));
		for (Comando c : e.comandos()) {
			campos.add(c.tipo);
			campos.add(Integer.toString(c.args.length));
			for (String a : c.args) {
				campos.add(a);
			}
		}
		StringBuilder sb = new StringBuilder();
		for (int i = 0; i < campos.size(); i++) {
			if (i > 0) {
				sb.append('|');
			}
			sb.append(escapar(campos.get(i)));
		}
		return sb.toString();
	}

	static Entrada decodificar(String linea) {
		List<String> c = partir(linea);
		int k = 0;
		long ts = Long.parseLong(c.get(k++));
		int dia = Integer.parseInt(c.get(k++));
		String desc = c.get(k++);
		String cat = c.get(k++);
		int n = Integer.parseInt(c.get(k++));
		List<Comando> cmds = new ArrayList<>();
		for (int i = 0; i < n; i++) {
			String tipo = c.get(k++);
			int na = Integer.parseInt(c.get(k++));
			String[] args = new String[na];
			for (int j = 0; j < na; j++) {
				args[j] = c.get(k++);
			}
			cmds.add(new Comando(tipo, args, true));
		}
		return new Entrada(ts, dia, desc, cat, cmds);
	}

	private static String escapar(String s) {
		if (s == null) {
			return "\\0";
		}
		StringBuilder sb = new StringBuilder();
		for (char ch : s.toCharArray()) {
			switch (ch) {
				case '\\' -> sb.append("\\\\");
				case '|' -> sb.append("\\p");
				case '\n' -> sb.append("\\n");
				case '\r' -> sb.append("\\r");
				default -> sb.append(ch);
			}
		}
		return sb.toString();
	}

	private static List<String> partir(String linea) {
		List<String> res = new ArrayList<>();
		StringBuilder sb = new StringBuilder();
		boolean nulo = false;
		for (int i = 0; i < linea.length(); i++) {
			char ch = linea.charAt(i);
			if (ch == '\\' && i + 1 < linea.length()) {
				char n = linea.charAt(++i);
				switch (n) {
					case '\\' -> sb.append('\\');
					case 'p' -> sb.append('|');
					case 'n' -> sb.append('\n');
					case 'r' -> sb.append('\r');
					case '0' -> nulo = true;
					default -> sb.append(n);
				}
			} else if (ch == '|') {
				res.add(nulo ? null : sb.toString());
				sb.setLength(0);
				nulo = false;
			} else {
				sb.append(ch);
			}
		}
		res.add(nulo ? null : sb.toString());
		return res;
	}
}
