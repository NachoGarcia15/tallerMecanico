package taller.herramientas;

import java.io.ByteArrayOutputStream;
import java.io.DataOutputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

import javax.imageio.ImageIO;

import taller.ui.Logo;

/** Genera el icono .ico de la aplicación (imágenes PNG de 16 a 256 px) a partir del logotipo. */
public final class GenerarIcono {

	private GenerarIcono() {
	}

	public static void main(String[] args) throws IOException {
		int[] tamanos = { 16, 24, 32, 48, 64, 128, 256 };
		List<byte[]> pngs = new ArrayList<>();
		for (int t : tamanos) {
			ByteArrayOutputStream b = new ByteArrayOutputStream();
			ImageIO.write(Logo.imagen(t), "png", b);
			pngs.add(b.toByteArray());
		}
		try (DataOutputStream o = new DataOutputStream(new FileOutputStream(args[0]))) {
			escribir16(o, 0);
			escribir16(o, 1);
			escribir16(o, tamanos.length);
			int offset = 6 + 16 * tamanos.length;
			for (int i = 0; i < tamanos.length; i++) {
				o.writeByte(tamanos[i] >= 256 ? 0 : tamanos[i]);
				o.writeByte(tamanos[i] >= 256 ? 0 : tamanos[i]);
				o.writeByte(0);
				o.writeByte(0);
				escribir16(o, 1);
				escribir16(o, 32);
				escribir32(o, pngs.get(i).length);
				escribir32(o, offset);
				offset += pngs.get(i).length;
			}
			for (byte[] p : pngs) {
				o.write(p);
			}
		}
	}

	private static void escribir16(DataOutputStream o, int v) throws IOException {
		o.writeByte(v & 0xff);
		o.writeByte((v >> 8) & 0xff);
	}

	private static void escribir32(DataOutputStream o, int v) throws IOException {
		escribir16(o, v & 0xffff);
		escribir16(o, (v >> 16) & 0xffff);
	}
}
