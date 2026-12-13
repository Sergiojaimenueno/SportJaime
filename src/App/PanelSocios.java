package App;

import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.event.ListSelectionEvent;
import javax.swing.event.ListSelectionListener;
import javax.swing.table.DefaultTableModel;

// Pestaña 1: formulario de socios + JTable
public class PanelSocios extends JPanel {

	// Fuera del constructor para poder usarlos en los otros métodos
	JTextField txtNombre, txtApellidos, txtTelefono, txtEdad;
	JComboBox<String> cmbCuota;
	JTable tabla;
	DefaultTableModel modelo;   // el "modelo" guarda las filas que enseña la JTable

	public PanelSocios() {
		setLayout(null);   // yo coloco cada cosa con setBounds(x, y, ancho, alto)

		// ---------- FORMULARIO ----------
		JLabel lblNombre = new JLabel("Nombre:");
		lblNombre.setBounds(20, 20, 80, 25);
		add(lblNombre);
		txtNombre = new JTextField();
		txtNombre.setBounds(100, 20, 180, 25);
		add(txtNombre);

		JLabel lblApellidos = new JLabel("Apellidos:");
		lblApellidos.setBounds(20, 55, 80, 25);
		add(lblApellidos);
		txtApellidos = new JTextField();
		txtApellidos.setBounds(100, 55, 180, 25);
		add(txtApellidos);

		JLabel lblTelefono = new JLabel("Teléfono:");
		lblTelefono.setBounds(20, 90, 80, 25);
		add(lblTelefono);
		txtTelefono = new JTextField();
		txtTelefono.setBounds(100, 90, 180, 25);
		add(txtTelefono);

		JLabel lblEdad = new JLabel("Edad:");
		lblEdad.setBounds(20, 125, 80, 25);
		add(lblEdad);
		txtEdad = new JTextField();
		txtEdad.setBounds(100, 125, 60, 25);
		add(txtEdad);

		JLabel lblCuota = new JLabel("Cuota:");
		lblCuota.setBounds(20, 160, 80, 25);
		add(lblCuota);
		String[] cuotas = { "Básica", "Completa", "Estudiante" };
		cmbCuota = new JComboBox<String>(cuotas);
		cmbCuota.setBounds(100, 160, 180, 25);
		add(cmbCuota);

		// ---------- BOTONES ----------
		JButton btnAlta = new JButton("Dar de alta");
		btnAlta.setBounds(20, 210, 125, 30);
		add(btnAlta);

		JButton btnModificar = new JButton("Modificar");
		btnModificar.setBounds(155, 210, 125, 30);
		add(btnModificar);

		JButton btnEliminar = new JButton("Eliminar");
		btnEliminar.setBounds(20, 250, 125, 30);
		add(btnEliminar);

		JButton btnLimpiar = new JButton("Limpiar");
		btnLimpiar.setBounds(155, 250, 125, 30);
		add(btnLimpiar);

		// ---------- TABLA ----------
		String[] columnas = { "Nombre", "Apellidos", "Teléfono", "Edad", "Cuota" };
		modelo = new DefaultTableModel(columnas, 0) {
			// que el usuario no pueda escribir directamente en las celdas
			@Override
			public boolean isCellEditable(int fila, int columna) {
				return false;
			}
		};
		tabla = new JTable(modelo);
		tabla.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);   // solo una fila a la vez
		tabla.getTableHeader().setReorderingAllowed(false);            // no mover columnas
		JScrollPane scroll = new JScrollPane(tabla);   // el scroll da la barra y los títulos
		scroll.setBounds(310, 20, 550, 470);
		add(scroll);

		actualizarTabla();   // LLAMADO: pinta los socios de ejemplo

		// ---------- EVENTOS ----------

		btnAlta.addActionListener(new ActionListener() {
			@Override
			public void actionPerformed(ActionEvent e) {
				anadirSocio();
			}
		});

		btnModificar.addActionListener(new ActionListener() {
			@Override
			public void actionPerformed(ActionEvent e) {
				modificarSocio();
			}
		});

		btnEliminar.addActionListener(new ActionListener() {
			@Override
			public void actionPerformed(ActionEvent e) {
				eliminarSocio();
			}
		});

		btnLimpiar.addActionListener(new ActionListener() {
			@Override
			public void actionPerformed(ActionEvent e) {
				limpiarFormulario();
			}
		});

		tabla.getSelectionModel().addListSelectionListener(new ListSelectionListener() {
			@Override
			public void valueChanged(ListSelectionEvent e) {
				if (!e.getValueIsAdjusting()) {
					cargarSocioSeleccionado();
				}
			}
		});
	}

	// VALIDAR EL FORMULARIO
	private boolean validarFormulario(int filaActual) {
		String telefono = txtTelefono.getText().trim();

		if (txtNombre.getText().trim().isEmpty() || txtApellidos.getText().trim().isEmpty()
				|| telefono.isEmpty() || txtEdad.getText().trim().isEmpty()
				|| cmbCuota.getSelectedItem() == null) {
			mostrarAviso("Completa todos los campos.");
			return false;
		}

		try {
			if (leerEdad() <= 0) {
				mostrarAviso("La edad debe ser mayor que cero.");
				return false;
			}
		} catch (NumberFormatException ex) {
			mostrarAviso("Introduce un número entero en la edad.");
			return false;
		}

		// Al modificar, no comparo el teléfono con el del propio socio.
		for (int i = 0; i < modelo.getRowCount(); i++) {
			String otroTelefono = modelo.getValueAt(i, 2).toString();
			if (i != filaActual && telefono.replace(" ", "").equals(otroTelefono.replace(" ", ""))) {
				mostrarAviso("Ya existe un socio con ese teléfono.");
				return false;
			}
		}
		return true;
	}

	private int leerEdad() {
		return Integer.parseInt(txtEdad.getText().trim());
	}

	// AÑADIR
	private void anadirSocio() {
		// En un alta se comprueban todas las filas.
		if (!validarFormulario(-1)) {
			return;
		}

		String nombre = txtNombre.getText().trim();
		String apellidos = txtApellidos.getText().trim();
		String telefono = txtTelefono.getText().trim();
		int edad = leerEdad();
		String cuota = (String) cmbCuota.getSelectedItem();

		SportJaime.socios.add(new Socio(nombre, apellidos, telefono, edad, cuota));
		modelo.addRow(new Object[] { nombre, apellidos, telefono, edad, cuota });
		limpiarFormulario();
	}

	// CARGAR LA FILA SELECCIONADA
	private void cargarSocioSeleccionado() {
		int fila = tabla.getSelectedRow();
		if (fila == -1) {
			return;
		}

		txtNombre.setText(modelo.getValueAt(fila, 0).toString());
		txtApellidos.setText(modelo.getValueAt(fila, 1).toString());
		txtTelefono.setText(modelo.getValueAt(fila, 2).toString());
		txtEdad.setText(modelo.getValueAt(fila, 3).toString());
		cmbCuota.setSelectedItem(modelo.getValueAt(fila, 4));
	}

	// MODIFICAR
	private void modificarSocio() {
		int fila = tabla.getSelectedRow();
		if (fila == -1) {
			mostrarAviso("Selecciona el socio que quieres modificar.");
			return;
		}
		if (!validarFormulario(fila)) {
			return;
		}

		// Actualizo el socio de la lista y después su fila en la tabla.
		Socio socio = SportJaime.socios.get(fila);
		socio.nombre = txtNombre.getText().trim();
		socio.apellidos = txtApellidos.getText().trim();
		socio.telefono = txtTelefono.getText().trim();
		socio.edad = leerEdad();
		socio.cuota = (String) cmbCuota.getSelectedItem();

		modelo.setValueAt(socio.nombre, fila, 0);
		modelo.setValueAt(socio.apellidos, fila, 1);
		modelo.setValueAt(socio.telefono, fila, 2);
		modelo.setValueAt(socio.edad, fila, 3);
		modelo.setValueAt(socio.cuota, fila, 4);
		limpiarFormulario();
	}

	// ELIMINAR
	private void eliminarSocio() {
		int fila = tabla.getSelectedRow();
		if (fila == -1) {
			mostrarAviso("Selecciona el socio que quieres eliminar.");
			return;
		}

		String nombre = SportJaime.socios.get(fila).nombreCompleto();
		int respuesta = JOptionPane.showConfirmDialog(this,
				"¿Quieres eliminar a " + nombre + "?", "Confirmar eliminación",
				JOptionPane.YES_NO_OPTION);

		if (respuesta == JOptionPane.YES_OPTION) {
			SportJaime.socios.remove(fila);
			modelo.removeRow(fila);
			limpiarFormulario();
		}
	}

	private void mostrarAviso(String mensaje) {
		JOptionPane.showMessageDialog(this, mensaje, "Revisa los datos", JOptionPane.WARNING_MESSAGE);
	}

	// CREADO: vacía la tabla y la vuelve a rellenar con la lista de socios
	void actualizarTabla() {
		modelo.setRowCount(0);   // borra todas las filas
		for (Socio s : SportJaime.socios) {
			modelo.addRow(new Object[] { s.nombre, s.apellidos, s.telefono, s.edad, s.cuota });
		}
	}

	// CREADO: deja el formulario vacío
	private void limpiarFormulario() {
		txtNombre.setText("");
		txtApellidos.setText("");
		txtTelefono.setText("");
		txtEdad.setText("");
		cmbCuota.setSelectedIndex(0);
		tabla.clearSelection();
		txtNombre.requestFocusInWindow();
	}
}
