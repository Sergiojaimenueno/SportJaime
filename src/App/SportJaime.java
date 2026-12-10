package App;

import java.awt.event.ActionEvent;
import java.util.ArrayList;
import java.awt.event.ActionListener;

import javax.swing.JFrame;
import javax.swing.JMenu;
import javax.swing.JMenuBar;
import javax.swing.JMenuItem;
import javax.swing.JOptionPane;
import javax.swing.JTabbedPane;
import javax.swing.SwingUtilities;

public class SportJaime {

	public static final String NOMBRE_GIMNASIO = "SportJaime";
	
	// Días de la semana (los usarán reservas y la gráfica)
	public static final String[] DIAS = { "Lunes", "Martes", "Miércoles", "Jueves", "Viernes", "Sábado", "Domingo" };

	// LISTAS COMPARTIDAS: las "carpetas" donde se guardan los datos
	public static ArrayList<Socio> socios = new ArrayList<Socio>();
	public static ArrayList<Actividad> actividades = new ArrayList<Actividad>();
	public static ArrayList<Reserva> reservas = new ArrayList<Reserva>();

	// Las pestañas. static para poder usarlas desde el menú
	static JTabbedPane pestanas;
	static PanelSocios panelSocios;
	static PanelReservas panelReservas;
	static PanelGrafica panelGrafica;
	static PanelOcupacion panelOcupacion;

	public static void main(String[] args) {
		SwingUtilities.invokeLater(new Runnable() {
			@Override
			public void run() {
				cargarDatos();     
				System.out.println("Socios: " + socios.size() + "  Actividades: " + actividades.size() + "  Reservas: " + reservas.size());			
				crearVentana();   
			}
		});
	}
	
	// CREADO: mete las actividades y unos datos de ejemplo
	static void cargarDatos() {
		actividades.add(new Actividad("Yoga", 20));
		actividades.add(new Actividad("Spinning", 15));
		actividades.add(new Actividad("Pilates", 12));
		actividades.add(new Actividad("CrossFit", 10));
		actividades.add(new Actividad("Zumba", 16));

		Socio s1 = new Socio("Lucía", "Martín Gil", "600111222", 24, "Estudiante");
		Socio s2 = new Socio("Pablo", "Ruiz Soto", "600333444", 35, "Completa");
		Socio s3 = new Socio("Marta", "López Vega", "600555666", 41, "Básica");
		socios.add(s1);
		socios.add(s2);
		socios.add(s3);

		// new Reserva(socio, actividad, día, plazas). get(0) = la primera actividad (Yoga)
		reservas.add(new Reserva(s1, actividades.get(0), "Lunes", 2));
		reservas.add(new Reserva(s2, actividades.get(1), "Martes", 3));
		reservas.add(new Reserva(s3, actividades.get(3), "Martes", 6));
		reservas.add(new Reserva(s2, actividades.get(0), "Miércoles", 4));
		reservas.add(new Reserva(s1, actividades.get(2), "Viernes", 1));
	}

	// CREADO: monta la ventana con el menú y las pestañas
	static void crearVentana() {
		JFrame ventana = new JFrame(NOMBRE_GIMNASIO + " - Gestión del centro deportivo");
		ventana.setSize(900, 600);
		ventana.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

		// 1. Creo las 4 pantallas
		panelSocios = new PanelSocios();
		panelReservas = new PanelReservas();
		panelGrafica = new PanelGrafica();
		panelOcupacion = new PanelOcupacion();

		// 2. Las meto en el JTabbedPane, cada una en su pestaña
		pestanas = new JTabbedPane();
		pestanas.addTab("Socios", panelSocios);
		pestanas.addTab("Actividades y reservas", panelReservas);
		pestanas.addTab("Gráfica", panelGrafica);
		pestanas.addTab("Ocupación", panelOcupacion);
		ventana.add(pestanas);

		// 3. La barra de menú
		ventana.setJMenuBar(crearMenu());   // LLAMADO
		ventana.setLocationRelativeTo(null);
		ventana.setVisible(true);   // siempre lo último
	}

	// CREADO: devuelve la barra de menú ya montada
	static JMenuBar crearMenu() {
		JMenuBar barra = new JMenuBar();

		// Menú "Archivo" con Salir
		JMenu menuArchivo = new JMenu("Archivo");
		JMenuItem itemSalir = new JMenuItem("Salir");
		itemSalir.addActionListener(new ActionListener() {
			@Override
			public void actionPerformed(ActionEvent e) {
				System.exit(0);   // cierra el programa
			}
		});
		menuArchivo.add(itemSalir);

		// Menú "Ir a": cada opción cambia de pestaña (0, 1, 2, 3)
		JMenu menuIr = new JMenu("Ir a");
		String[] nombres = { "Socios", "Actividades y reservas", "Gráfica", "Ocupación" };
		for (int i = 0; i < nombres.length; i++) {
			JMenuItem item = new JMenuItem(nombres[i]);
			final int numeroPestana = i;   // final para poder usarla dentro del listener
			item.addActionListener(new ActionListener() {
				@Override
				public void actionPerformed(ActionEvent e) {
					pestanas.setSelectedIndex(numeroPestana);
				}
			});
			menuIr.add(item);
		}

		// Menú "Ayuda" con Acerca de
		JMenu menuAyuda = new JMenu("Ayuda");
		JMenuItem itemAcerca = new JMenuItem("Acerca de");
		itemAcerca.addActionListener(new ActionListener() {
			@Override
			public void actionPerformed(ActionEvent e) {
				JOptionPane.showMessageDialog(null,
						NOMBRE_GIMNASIO + "\nGestión de socios, reservas y ocupación\nDesarrollo de Interfaces");
			}
		});
		menuAyuda.add(itemAcerca);

		barra.add(menuArchivo);
		barra.add(menuIr);
		barra.add(menuAyuda);
		return barra;
	}
}