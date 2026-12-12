package taller.ui;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Insets;
import java.awt.event.FocusAdapter;
import java.awt.event.FocusEvent;
import java.awt.geom.RoundRectangle2D;

import javax.swing.JTextField;
import javax.swing.border.EmptyBorder;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;

/** Campo de texto redondeado con placeholder, anillo de foco animado y estado de error. */
public class Campo extends JTextField {

	private String placeholder;
	private String icono;
	private String sufijo;
	private boolean error;
	private final Anim.Valor foco = new Anim.Valor(this, 0);

	public Campo(String placeholder) {
		this(placeholder, "");
	}

	public Campo(String placeholder, String valor) {
		super(valor == null ? "" : valor);
		this.placeholder = placeholder;
		setOpaque(false);
		setFont(Tema.f(13.5f));
		actualizarBorde();
		addFocusListener(new FocusAdapter() {
			@Override
			public void focusGained(FocusEvent e) {
				foco.ir(1);
			}

			@Override
			public void focusLost(FocusEvent e) {
				foco.ir(0);
			}
		});
		getDocument().addDocumentListener(new DocumentListener() {
			@Override
			public void insertUpdate(DocumentEvent e) {
				limpiarError();
			}

			@Override
			public void removeUpdate(DocumentEvent e) {
				limpiarError();
			}

			@Override
			public void changedUpdate(DocumentEvent e) {
			}
		});
	}

	private void limpiarError() {
		if (error) {
			error = false;
			repaint();
		}
	}

	private void actualizarBorde() {
		int izq = icono != null ? 36 : 12;
		int der = 12;
		if (sufijo != null) {
			der += getFontMetrics(getFont()).stringWidth(sufijo) + 6;
		}
		setBorder(new EmptyBorder(0, izq, 0, der));
	}

	public Campo icono(String nombre) {
		this.icono = nombre;
		actualizarBorde();
		return this;
	}

	public Campo sufijo(String s) {
		this.sufijo = s;
		actualizarBorde();
		return this;
	}

	public Campo alCambiar(Runnable r) {
		getDocument().addDocumentListener(new DocumentListener() {
			@Override
			public void insertUpdate(DocumentEvent e) {
				r.run();
			}

			@Override
			public void removeUpdate(DocumentEvent e) {
				r.run();
			}

			@Override
			public void changedUpdate(DocumentEvent e) {
				r.run();
			}
		});
		return this;
	}

	public void setError(boolean e) {
		this.error = e;
		repaint();
	}

	public String valor() {
		return getText().trim();
	}

	@Override
	public Dimension getPreferredSize() {
		Dimension d = super.getPreferredSize();
		return new Dimension(Math.max(d.width, 80), 40);
	}

	@Override
	public Color getForeground() {
		return Tema.p().texto;
	}

	@Override
	public Color getCaretColor() {
		return Tema.p().acento;
	}

	@Override
	public Color getSelectionColor() {
		return Tema.alfa(Tema.p().acento, 70);
	}

	@Override
	public Color getSelectedTextColor() {
		return Tema.p().texto;
	}

	@Override
	public Color getDisabledTextColor() {
		return Tema.p().textoTer;
	}

	@Override
	protected void paintComponent(Graphics g0) {
		Graphics2D g = Tema.g2(g0);
		Tema.Paleta p = Tema.p();
		double f = foco.get();
		double w = getWidth(), h = getHeight();
		RoundRectangle2D.Double forma = new RoundRectangle2D.Double(0.5, 0.5, w - 1, h - 1, 12, 12);
		g.setColor(!isEnabled() ? p.superficieAlt : p.oscuro ? Tema.mezcla(p.superficie, p.fondo, 0.45) : p.superficie);
		g.fill(forma);
		if (f > 0.01 && !error) {
			g.setColor(Tema.alfa(p.acento, (int) (45 * f)));
			g.setStroke(new BasicStroke(3.5f));
			g.draw(new RoundRectangle2D.Double(0.5, 0.5, w - 1, h - 1, 12, 12));
		}
		Color borde = error ? p.peligro : Tema.mezcla(p.bordeFuerte, p.acento, f);
		g.setColor(borde);
		g.setStroke(new BasicStroke(1f));
		g.draw(forma);
		Insets in = getInsets();
		if (icono != null) {
			Iconos.pintar(g, icono, 11, (h - 17) / 2, 17, Tema.mezcla(p.textoTer, p.textoSec, f));
		}
		if (getText().isEmpty() && placeholder != null) {
			g.setFont(getFont());
			g.setColor(p.textoTer);
			FontMetrics fm = g.getFontMetrics();
			g.drawString(placeholder, in.left + 2, (int) ((h - fm.getHeight()) / 2 + fm.getAscent()));
		}
		if (sufijo != null) {
			g.setFont(getFont());
			g.setColor(p.textoTer);
			FontMetrics fm = g.getFontMetrics();
			g.drawString(sufijo, (float) (w - 12 - fm.stringWidth(sufijo)),
					(float) ((h - fm.getHeight()) / 2 + fm.getAscent()));
		}
		g.dispose();
		super.paintComponent(g0);
	}
}
