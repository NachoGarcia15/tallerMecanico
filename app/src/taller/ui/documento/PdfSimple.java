package taller.ui.documento;

import java.awt.Color;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.OutputStream;
import java.nio.charset.Charset;
import java.nio.charset.CharsetEncoder;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.zip.Deflater;
import java.util.zip.DeflaterOutputStream;

/**
 * Generador mínimo de PDF 1.4 sin dependencias: Helvetica (WinAnsi, con tildes y €), texto,
 * rectángulos (también redondeados) y líneas. Suficiente para facturas.
 */
public class PdfSimple implements Lienzo {

	private static final Charset WIN = Charset.forName("windows-1252");
	private final List<StringBuilder> paginas = new ArrayList<>();
	private StringBuilder actual;
	private final String titulo;

	public PdfSimple(String titulo) {
		this.titulo = titulo;
		nuevaPagina();
	}

	@Override
	public void nuevaPagina() {
		actual = new StringBuilder();
		paginas.add(actual);
	}

	private static String n(double v) {
		return String.format(Locale.ROOT, "%.2f", v);
	}

	private void color(Color c, boolean relleno) {
		actual.append(n(c.getRed() / 255.0)).append(' ').append(n(c.getGreen() / 255.0)).append(' ')
				.append(n(c.getBlue() / 255.0)).append(relleno ? " rg\n" : " RG\n");
	}

	private static double py(double y) {
		return ALTO - y;
	}

	@Override
	public void texto(String s, double x, double y, double tam, boolean negrita, Color c) {
		if (s == null || s.isEmpty()) {
			return;
		}
		color(c, true);
		actual.append("BT /").append(negrita ? "F2 " : "F1 ").append(n(tam)).append(" Tf ").append(n(x)).append(' ')
				.append(n(py(y))).append(" Td (").append(escapar(s)).append(") Tj ET\n");
	}

	private static String escapar(String s) {
		CharsetEncoder enc = WIN.newEncoder();
		StringBuilder sb = new StringBuilder();
		for (char ch : s.toCharArray()) {
			char c = ch == '→' ? '>' : ch;
			if (!enc.canEncode(c)) {
				c = '?';
			}
			byte b = String.valueOf(c).getBytes(WIN)[0];
			int v = b & 0xFF;
			if (c == '(' || c == ')' || c == '\\') {
				sb.append('\\').append(c);
			} else if (v < 32 || v > 126) {
				sb.append('\\').append(String.format("%03o", v));
			} else {
				sb.append(c);
			}
		}
		return sb.toString();
	}

	@Override
	public void rect(double x, double y, double w, double h, Color relleno) {
		color(relleno, true);
		actual.append(n(x)).append(' ').append(n(py(y + h))).append(' ').append(n(w)).append(' ').append(n(h))
				.append(" re f\n");
	}

	@Override
	public void rectRedondeado(double x, double y, double w, double h, double r, Color relleno) {
		r = Math.min(r, Math.min(w, h) / 2);
		double k = 0.5523 * r;
		double x0 = x, y0 = py(y + h), x1 = x + w, y1 = py(y);
		color(relleno, true);
		actual.append(n(x0 + r)).append(' ').append(n(y0)).append(" m\n");
		actual.append(n(x1 - r)).append(' ').append(n(y0)).append(" l\n");
		curva(x1 - r + k, y0, x1, y0 + r - k, x1, y0 + r);
		actual.append(n(x1)).append(' ').append(n(y1 - r)).append(" l\n");
		curva(x1, y1 - r + k, x1 - r + k, y1, x1 - r, y1);
		actual.append(n(x0 + r)).append(' ').append(n(y1)).append(" l\n");
		curva(x0 + r - k, y1, x0, y1 - r + k, x0, y1 - r);
		actual.append(n(x0)).append(' ').append(n(y0 + r)).append(" l\n");
		curva(x0, y0 + r - k, x0 + r - k, y0, x0 + r, y0);
		actual.append("f\n");
	}

	private void curva(double a, double b, double c, double d, double e, double f) {
		actual.append(n(a)).append(' ').append(n(b)).append(' ').append(n(c)).append(' ').append(n(d)).append(' ')
				.append(n(e)).append(' ').append(n(f)).append(" c\n");
	}

	@Override
	public void linea(double x1, double y1, double x2, double y2, double grosor, Color c) {
		color(c, false);
		actual.append(n(grosor)).append(" w ").append(n(x1)).append(' ').append(n(py(y1))).append(" m ").append(n(x2))
				.append(' ').append(n(py(y2))).append(" l S\n");
	}

	@Override
	public void forma(java.awt.Shape s, Color relleno) {
		color(relleno, true);
		java.awt.geom.PathIterator it = s.getPathIterator(null);
		double[] c = new double[6];
		double cx = 0, cy = 0;
		while (!it.isDone()) {
			int tipo = it.currentSegment(c);
			switch (tipo) {
				case java.awt.geom.PathIterator.SEG_MOVETO -> {
					actual.append(n(c[0])).append(' ').append(n(py(c[1]))).append(" m\n");
					cx = c[0];
					cy = c[1];
				}
				case java.awt.geom.PathIterator.SEG_LINETO -> {
					actual.append(n(c[0])).append(' ').append(n(py(c[1]))).append(" l\n");
					cx = c[0];
					cy = c[1];
				}
				case java.awt.geom.PathIterator.SEG_QUADTO -> {
					// cuadrática -> cúbica
					double c1x = cx + 2.0 / 3 * (c[0] - cx), c1y = cy + 2.0 / 3 * (c[1] - cy);
					double c2x = c[2] + 2.0 / 3 * (c[0] - c[2]), c2y = c[3] + 2.0 / 3 * (c[1] - c[3]);
					curva(c1x, py(c1y), c2x, py(c2y), c[2], py(c[3]));
					cx = c[2];
					cy = c[3];
				}
				case java.awt.geom.PathIterator.SEG_CUBICTO -> {
					curva(c[0], py(c[1]), c[2], py(c[3]), c[4], py(c[5]));
					cx = c[4];
					cy = c[5];
				}
				default -> actual.append("h\n");
			}
			it.next();
		}
		actual.append(it.getWindingRule() == java.awt.geom.PathIterator.WIND_EVEN_ODD ? "f*\n" : "f\n");
	}

	/** Escribe el documento completo. */
	public void escribir(OutputStream out) throws IOException {
		ByteArrayOutputStream buf = new ByteArrayOutputStream();
		List<Integer> offsets = new ArrayList<>();
		escribirAscii(buf, "%PDF-1.4\n%âãÏÓ\n");
		int np = paginas.size();
		// 1 catálogo, 2 páginas, 3 F1, 4 F2, 5 info, luego (página, contenido) por página
		int total = 5 + np * 2;
		String[] objs = new String[total + 1];
		byte[][] flujos = new byte[total + 1][];
		StringBuilder kids = new StringBuilder();
		for (int i = 0; i < np; i++) {
			kids.append(6 + i * 2).append(" 0 R ");
		}
		objs[1] = "<< /Type /Catalog /Pages 2 0 R >>";
		objs[2] = "<< /Type /Pages /Kids [" + kids + "] /Count " + np + " >>";
		objs[3] = "<< /Type /Font /Subtype /Type1 /BaseFont /Helvetica /Encoding /WinAnsiEncoding >>";
		objs[4] = "<< /Type /Font /Subtype /Type1 /BaseFont /Helvetica-Bold /Encoding /WinAnsiEncoding >>";
		objs[5] = "<< /Title (" + escapar(titulo) + ") /Producer (Rodaje - Gestion de taller) >>";
		for (int i = 0; i < np; i++) {
			int po = 6 + i * 2, co = po + 1;
			objs[po] = "<< /Type /Page /Parent 2 0 R /MediaBox [0 0 " + n(ANCHO) + " " + n(ALTO) + "] "
					+ "/Resources << /Font << /F1 3 0 R /F2 4 0 R >> >> /Contents " + co + " 0 R >>";
			byte[] crudo = paginas.get(i).toString().getBytes(StandardCharsets.ISO_8859_1);
			ByteArrayOutputStream z = new ByteArrayOutputStream();
			try (DeflaterOutputStream d = new DeflaterOutputStream(z, new Deflater(Deflater.BEST_COMPRESSION))) {
				d.write(crudo);
			}
			flujos[co] = z.toByteArray();
			objs[co] = "<< /Length " + flujos[co].length + " /Filter /FlateDecode >>";
		}
		for (int i = 1; i <= total; i++) {
			offsets.add(buf.size());
			escribirAscii(buf, i + " 0 obj\n" + objs[i] + "\n");
			if (flujos[i] != null) {
				escribirAscii(buf, "stream\n");
				buf.write(flujos[i]);
				escribirAscii(buf, "\nendstream\n");
			}
			escribirAscii(buf, "endobj\n");
		}
		int xref = buf.size();
		StringBuilder sb = new StringBuilder("xref\n0 " + (total + 1) + "\n0000000000 65535 f \n");
		for (int off : offsets) {
			sb.append(String.format("%010d 00000 n \n", off));
		}
		sb.append("trailer\n<< /Size ").append(total + 1).append(" /Root 1 0 R /Info 5 0 R >>\nstartxref\n").append(xref)
				.append("\n%%EOF\n");
		escribirAscii(buf, sb.toString());
		buf.writeTo(out);
	}

	private static void escribirAscii(ByteArrayOutputStream b, String s) {
		byte[] x = s.getBytes(StandardCharsets.ISO_8859_1);
		b.write(x, 0, x.length);
	}
}
