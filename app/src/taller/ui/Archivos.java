package taller.ui;

import java.awt.FileDialog;
import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.List;

/** Exportación de ficheros (CSV para hojas de cálculo) con el diálogo nativo de guardado. */
public final class Archivos {

	private Archivos() {
	}

	/** Pide al usuario dónde guardar. Devuelve null si cancela. */
	public static File elegirDestino(String titulo, String nombre, String extension) {
		FileDialog fd = new FileDialog(Ctx.ventana, titulo, FileDialog.SAVE);
		fd.setFile(nombre);
		fd.setFilenameFilter((dir, n) -> n.toLowerCase().endsWith(extension));
		fd.setVisible(true);
		if (fd.getFile() == null) {
			return null;
		}
		String f = fd.getFile();
		if (!f.toLowerCase().endsWith(extension)) {
			f += extension;
		}
		return new File(fd.getDirectory(), f);
	}

	/** RF53 · Exporta filas a CSV (separador «;», UTF-8 con BOM para que Excel lea las tildes). */
	public static void exportarCsv(String nombre, List<String[]> filas) {
		File destino = elegirDestino("Exportar a CSV", nombre + ".csv", ".csv");
		if (destino == null) {
			return;
		}
		StringBuilder sb = new StringBuilder("﻿");
		for (String[] f : filas) {
			for (int i = 0; i < f.length; i++) {
				if (i > 0) {
					sb.append(';');
				}
				sb.append(celda(f[i]));
			}
			sb.append("\r\n");
		}
		try {
			Files.writeString(destino.toPath(), sb.toString(), StandardCharsets.UTF_8);
			Toasts.exito("Exportado", (filas.size() - 1) + " filas guardadas en " + destino.getName());
		} catch (IOException e) {
			Toasts.error("No se pudo guardar", e.getMessage());
		}
	}

	static String celda(String s) {
		if (s == null) {
			return "";
		}
		if (s.contains(";") || s.contains("\"") || s.contains("\n") || s.contains("\r")) {
			return "\"" + s.replace("\"", "\"\"") + "\"";
		}
		return s;
	}

	/** Número con coma decimal y sin separador de miles (adecuado para Excel en español). */
	public static String num(double v) {
		return String.format(java.util.Locale.of("es", "ES"), "%.2f", v);
	}
}
