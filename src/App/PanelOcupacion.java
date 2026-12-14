package App;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Font;
import java.awt.GridLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.ComponentAdapter;
import java.awt.event.ComponentEvent;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JProgressBar;
import javax.swing.SwingConstants;
import javax.swing.Timer;

public class PanelOcupacion extends JPanel {

	private JComboBox<Actividad> cmbActividad;
	private JLabel lblOcupadas, lblMaximo, lblPorcentaje;
	private JProgressBar barra;
	private JButton btnActualizar;
	private Timer timer;
	private int valorActual = 0;
	private int objetivo = 0;

	public PanelOcupacion() {
		setLayout(new BorderLayout(30, 20));
		setBorder(BorderFactory.createEmptyBorder(25, 55, 25, 55));

		JLabel titulo = new JLabel("Ocupación por actividad", SwingConstants.CENTER);
		titulo.setFont(new Font("Arial", Font.BOLD, 20));
		add(titulo, BorderLayout.NORTH);

		JPanel centro = new JPanel(new GridLayout(5, 1, 10, 15));
		cmbActividad = new JComboBox<Actividad>();
		for (Actividad actividad : SportJaime.actividades) {
			cmbActividad.addItem(actividad);
		}
		lblOcupadas = new JLabel();
		lblMaximo = new JLabel();
		lblPorcentaje = new JLabel();
		lblPorcentaje.setFont(new Font("Arial", Font.BOLD, 18));
		btnActualizar = new JButton("Actualizar ocupación");

		centro.add(cmbActividad);
		centro.add(lblOcupadas);
		centro.add(lblMaximo);
		centro.add(lblPorcentaje);
		centro.add(btnActualizar);
		add(centro, BorderLayout.CENTER);

		barra = new JProgressBar(JProgressBar.VERTICAL, 0, 100);
		barra.setStringPainted(true);
		barra.setPreferredSize(new java.awt.Dimension(110, 300));
		add(barra, BorderLayout.EAST);

		cmbActividad.addActionListener(new ActionListener() {
			@Override
			public void actionPerformed(ActionEvent e) {
				actualizarDatos();
			}
		});

		btnActualizar.addActionListener(new ActionListener() {
			@Override
			public void actionPerformed(ActionEvent e) {
				actualizarDatos();
			}
		});

		// Subo o bajo un punto cada 25 milisegundos.
		timer = new Timer(25, new ActionListener() {
			@Override
			public void actionPerformed(ActionEvent e) {
				if (valorActual < objetivo) {
					valorActual++;
				} else if (valorActual > objetivo) {
					valorActual--;
				} else {
					timer.stop();
				}
				barra.setValue(valorActual);
			}
		});

		// Al volver de Reservas se recalcula la ocupación.
		addComponentListener(new ComponentAdapter() {
			@Override
			public void componentShown(ComponentEvent e) {
				actualizarDatos();
			}

			@Override
			public void componentHidden(ComponentEvent e) {
				timer.stop();
			}
		});
	}

	private void actualizarDatos() {
		Actividad actividad = (Actividad) cmbActividad.getSelectedItem();
		if (actividad == null) {
			return;
		}

		int plazas = actividad.plazasOcupadas();
		int maximo = actividad.aforo;
		objetivo = 0;
		if (maximo > 0) {
			objetivo = plazas * 100 / maximo;
		}

		lblOcupadas.setText("Plazas ocupadas: " + plazas);
		lblMaximo.setText("Capacidad máxima: " + maximo);
		lblPorcentaje.setText("Ocupación: " + objetivo + " %");

		if (objetivo >= 90) {
			barra.setForeground(Color.RED);
		} else if (objetivo >= 70) {
			barra.setForeground(Color.ORANGE);
		} else {
			barra.setForeground(new Color(40, 160, 90));
		}

		if (timer.isRunning()) {
			timer.stop();
		}
		valorActual = barra.getValue();
		timer.start();
	}
}
