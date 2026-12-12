package taller.pruebas;

import java.io.FileOutputStream;
import java.nio.file.Files;
import java.nio.file.Path;

import taller.modelo.Diario;
import taller.modelo.Servicio;
import taller.modelo.Taller;
import taller.ui.documento.DocumentoFactura;
import taller.ui.documento.PdfSimple;
import tallermecanico.Factura;

/** Genera el PDF de cada factura de la demostración. */
public class PruebaPdf {
	public static void main(String[] args) throws Exception {
		Path dir = Files.createTempDirectory("taller-pdf");
		Taller t = new Taller();
		Servicio s = new Servicio(t, new Diario(dir.resolve("diario.txt")));
		s.reiniciar(true);
		Path out = Path.of(args[0]);
		Files.createDirectories(out);
		for (Factura f : t.facturas()) {
			PdfSimple pdf = new PdfSimple("Factura " + f.getNumero());
			int n = DocumentoFactura.dibujar(pdf, f, t);
			try (FileOutputStream o = new FileOutputStream(out.resolve(f.getNumero() + ".pdf").toFile())) {
				pdf.escribir(o);
			}
			System.out.println(f.getNumero() + " páginas=" + n);
		}
	}
}
