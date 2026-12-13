package App;

import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.ComponentAdapter;
import java.awt.event.ComponentEvent;

import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.table.DefaultTableModel;

public class PanelReservas extends JPanel {

	private JComboBox<Socio> cmbSocio;
	private JComboBox<Actividad> cmbActividad;
	private JComboBox<String> cmbDia;
	private JTextField txtPlazas;
	private JLabel lblAforo;
	private JTable tabla;
	private DefaultTableModel modelo;

	public PanelReservas() {
		setLayout(null);

		JLabel lblSocio = new JLabel("Socio:");
		lblSocio.setBounds(20, 20, 80, 25);
		add(lblSocio);
		cmbSocio = new JComboBox<Socio>();
		cmbSocio.setBounds(100, 20, 190, 25);
		add(cmbSocio);

		JLabel lblActividad = new JLabel("Actividad:");
		lblActividad.setBounds(20, 55, 80, 25);
		add(lblActividad);
		cmbActividad = new JComboBox<Actividad>();
		for (Actividad actividad : SportJaime.actividades) {
			cmbActividad.addItem(actividad);
		}
		cmbActividad.setBounds(100, 55, 190, 25);
		add(cmbActividad);

		JLabel lblDia = new JLabel("Día:");
		lblDia.setBounds(20, 90, 80, 25);
		add(lblDia);
		cmbDia = new JComboBox<String>(SportJaime.DIAS);
		cmbDia.setBounds(100, 90, 190, 25);
		add(cmbDia);

		JLabel lblPlazas = new JLabel("Plazas:");
		lblPlazas.setBounds(20, 125, 80, 25);
		add(lblPlazas);
		txtPlazas = new JTextField("1");
		txtPlazas.setBounds(100, 125, 60, 25);
		add(txtPlazas);

		lblAforo = new JLabel();
		lblAforo.setBounds(20, 160, 270, 25);
		add(lblAforo);

		JButton btnReservar = new JButton("Reservar");
		btnReservar.setBounds(20, 205, 270, 30);
		add(btnReservar);

		JButton btnEliminar = new JButton("Eliminar reserva seleccionada");
		btnEliminar.setBounds(20, 245, 270, 30);
		add(btnEliminar);

		String[] columnas = { "Socio", "Actividad", "Día", "Plazas" };
		modelo = new DefaultTableModel(columnas, 0) {
			@Override
			public boolean isCellEditable(int fila, int columna) {
				return false;
			}
		};
		tabla = new JTable(modelo);
		tabla.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
		tabla.getTableHeader().setReorderingAllowed(false);
		tabla.getColumnModel().getColumn(0).setPreferredWidth(180);
		JScrollPane scroll = new JScrollPane(tabla);
		scroll.setBounds(310, 20, 550, 470);
		add(scroll);

		btnReservar.addActionListener(new ActionListener() {
			@Override
			public void actionPerformed(ActionEvent e) {
				anadirReserva();
			}
		});

		btnEliminar.addActionListener(new ActionListener() {
			@Override
			public void actionPerformed(ActionEvent e) {
				eliminarReserva();
			}
		});

		cmbActividad.addActionListener(new ActionListener() {
			@Override
			public void actionPerformed(ActionEvent e) {
				actualizarAforo();
			}
		});

		// Al volver a esta pestaña puede haber cambios en los socios.
		addComponentListener(new ComponentAdapter() {
			@Override
			public void componentShown(ComponentEvent e) {
				actualizarDatos();
			}
		});
		actualizarDatos();
	}

	private void actualizarDatos() {
		Socio seleccionado = (Socio) cmbSocio.getSelectedItem();
		cmbSocio.removeAllItems();
		for (Socio socio : SportJaime.socios) {
			cmbSocio.addItem(socio);
		}
		if (SportJaime.socios.contains(seleccionado)) {
			cmbSocio.setSelectedItem(seleccionado);
		}

		modelo.setRowCount(0);
		for (Reserva r : SportJaime.reservas) {
			modelo.addRow(new Object[] { r.socio, r.actividad, r.dia, r.plazas });
		}
		actualizarAforo();
	}

	private void actualizarAforo() {
		Actividad actividad = (Actividad) cmbActividad.getSelectedItem();
		if (actividad == null) {
			lblAforo.setText("Sin actividades");
			return;
		}
		lblAforo.setText("Plazas libres: " + actividad.plazasLibres() + " de " + actividad.aforo);
	}

	private int leerPlazas() {
		return Integer.parseInt(txtPlazas.getText().trim());
	}

	private boolean validarFormulario() {
		Actividad actividad = (Actividad) cmbActividad.getSelectedItem();
		if (cmbSocio.getSelectedItem() == null || actividad == null || cmbDia.getSelectedItem() == null) {
			mostrarAviso("Selecciona un socio, una actividad y un día.");
			return false;
		}

		try {
			int plazas = leerPlazas();
			if (plazas <= 0) {
				mostrarAviso("Reserva al menos una plaza.");
				return false;
			}
			if (plazas > actividad.plazasLibres()) {
				mostrarAviso("No hay suficientes plazas. Quedan " + actividad.plazasLibres() + ".");
				return false;
			}
		} catch (NumberFormatException ex) {
			mostrarAviso("Introduce un número entero de plazas.");
			return false;
		}
		return true;
	}

	private void anadirReserva() {
		if (!validarFormulario()) {
			return;
		}

		Socio socio = (Socio) cmbSocio.getSelectedItem();
		Actividad actividad = (Actividad) cmbActividad.getSelectedItem();
		String dia = (String) cmbDia.getSelectedItem();
		int plazas = leerPlazas();

		SportJaime.reservas.add(new Reserva(socio, actividad, dia, plazas));
		modelo.addRow(new Object[] { socio, actividad, dia, plazas });
		txtPlazas.setText("1");
		actualizarAforo();
	}

	private void eliminarReserva() {
		int fila = tabla.getSelectedRow();
		if (fila == -1) {
			mostrarAviso("Selecciona la reserva que quieres eliminar.");
			return;
		}

		Reserva r = SportJaime.reservas.get(fila);
		int respuesta = JOptionPane.showConfirmDialog(this,
				"¿Eliminar la reserva de " + r.socio + " para " + r.actividad + " (" + r.dia + ")?",
				"Confirmar eliminación", JOptionPane.YES_NO_OPTION);

		if (respuesta == JOptionPane.YES_OPTION) {
			SportJaime.reservas.remove(fila);
			modelo.removeRow(fila);
			actualizarAforo();
		}
	}

	private void mostrarAviso(String mensaje) {
		JOptionPane.showMessageDialog(this, mensaje, "Revisa los datos", JOptionPane.WARNING_MESSAGE);
	}
}
