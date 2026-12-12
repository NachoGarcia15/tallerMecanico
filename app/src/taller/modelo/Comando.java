package taller.modelo;

import java.util.Arrays;

/** Operación elemental del diario: un tipo y sus argumentos en texto. */
public final class Comando {

	public final String tipo;
	public final String[] args;

	public Comando(String tipo, Object... args) {
		this.tipo = tipo;
		this.args = new String[args.length];
		for (int i = 0; i < args.length; i++) {
			this.args[i] = args[i] == null ? null : String.valueOf(args[i]);
		}
	}

	Comando(String tipo, String[] args, boolean crudo) {
		this.tipo = tipo;
		this.args = args;
	}

	public String s(int i) {
		return args[i];
	}

	public int i(int i) {
		return Integer.parseInt(args[i]);
	}

	public double d(int i) {
		return Double.parseDouble(args[i]);
	}

	public boolean b(int i) {
		return Boolean.parseBoolean(args[i]);
	}

	@Override
	public String toString() {
		return tipo + Arrays.toString(args);
	}
}
