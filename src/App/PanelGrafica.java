package App;

import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.util.ArrayList;
import javax.swing.JPanel;

public class PanelGrafica extends JPanel {

	public PanelGrafica() {
		setBackground(Color.WHITE);
	}

	// Una reserva puede incluir varias plazas, pero cuenta una sola vez.
	private int contarReservas(Actividad actividad) {
		int total = 0;
		for (Reserva r : SportJaime.reservas) {
			if (r.actividad == actividad) {
				total++;
			}
		}
		return total;
	}

	// Ordeno una copia para mantener el orden original del desplegable.
	private ArrayList<Actividad> obtenerRanking() {
		ArrayList<Actividad> ranking = new ArrayList<Actividad>();
		for (Actividad actividad : SportJaime.actividades) {
			int total = contarReservas(actividad);
			int posicion = 0;
			while (posicion < ranking.size() && contarReservas(ranking.get(posicion)) >= total) {
				posicion++;
			}
			ranking.add(posicion, actividad);
		}
		return ranking;
	}

	@Override
	protected void paintComponent(Graphics g) {
		super.paintComponent(g);
		Graphics2D g2 = (Graphics2D) g;
		ArrayList<Actividad> ranking = obtenerRanking();

		g2.setColor(new Color(32, 52, 75));
		g2.setFont(new Font("SansSerif", Font.BOLD, 22));
		g2.drawString("Reservas por actividad", 35, 42);
		if (ranking.isEmpty()) {
			return;
		}

		// El máximo vale al menos 1 para evitar dividir entre cero.
		int maximo = Math.max(1, contarReservas(ranking.get(0)));
		int ancho = Math.max(0, getWidth() - 210);
		int espacio = Math.max(30, (getHeight() - 85) / ranking.size());
		int alto = Math.min(34, espacio - 8);
		g2.setFont(new Font("SansSerif", Font.PLAIN, 16));

		for (int i = 0; i < ranking.size(); i++) {
			Actividad actividad = ranking.get(i);
			int total = contarReservas(actividad);
			int y = 65 + i * espacio + (espacio - alto) / 2;
			g2.setColor(new Color(32, 52, 75));
			g2.drawString(actividad.nombre, 35, y + alto / 2 + 6);
			g2.drawString("" + total, 155 + ancho, y + alto / 2 + 6);
			g2.setColor(new Color(234, 240, 245));
			g2.fillRect(140, y, ancho, alto);
			g2.setColor(new Color(28, 118, 166));
			g2.fillRect(140, y, ancho * total / maximo, alto);
		}
	}
}
