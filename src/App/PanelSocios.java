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

		JButton btnModificar = new JButton("Modificar");   // funcionará en el commit 5
		btnModificar.setBounds(155, 210, 125, 30);
		add(btnModificar);

		JButton btnEliminar = new JButton("Eliminar");     // funcionará en el commit 5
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

		// Al seleccionar una fila, sus datos pasan al formulario
		tabla.getSelectionModel().addListSelectionListener(new ListSelectionListener() {
			@Override
			public void valueChanged(ListSelectionEvent e) {
				int fila = tabla.getSelectedRow();
				if (fila != -1) {                       // -1 = no hay ninguna fila seleccionada
					Socio s = SportJaime.socios.get(fila);
					txtNombre.setText(s.nombre);
					txtApellidos.setText(s.apellidos);
					txtTelefono.setText(s.telefono);
					txtEdad.setText("" + s.edad);
					cmbCuota.setSelectedItem(s.cuota);
				}
			}
		});

		// ALTA
		btnAlta.addActionListener(new ActionListener() {
			@Override
			public void actionPerformed(ActionEvent e) {
				Socio nuevo = new Socio(txtNombre.getText().trim(), txtApellidos.getText().trim(),
						txtTelefono.getText().trim(), Integer.parseInt(txtEdad.getText().trim()),
						(String) cmbCuota.getSelectedItem());
				SportJaime.socios.add(nuevo);   // lo guardo en la "carpeta"
				actualizarTabla();              // LLAMADO
				limpiar();                      // LLAMADO
				JOptionPane.showMessageDialog(null, "Socio dado de alta");
			}
		});

		// LIMPIAR
		btnLimpiar.addActionListener(new ActionListener() {
			@Override
			public void actionPerformed(ActionEvent e) {
				limpiar();
			}
		});
	}

	// CREADO: vacía la tabla y la vuelve a rellenar con la lista de socios
	void actualizarTabla() {
		modelo.setRowCount(0);   // borra todas las filas
		for (Socio s : SportJaime.socios) {
			modelo.addRow(new Object[] { s.nombre, s.apellidos, s.telefono, s.edad, s.cuota });
		}
	}

	// CREADO: deja el formulario vacío
	void limpiar() {
		txtNombre.setText("");
		txtApellidos.setText("");
		txtTelefono.setText("");
		txtEdad.setText("");
		cmbCuota.setSelectedIndex(0);
		tabla.clearSelection();
	}
}