package App;

// Un socio del gimnasio. Solo guarda sus datos.
public class Socio {

	// ATRIBUTOS: los huecos de la ficha
	String nombre;
	String apellidos;
	String telefono;
	int edad;
	String cuota;

	// CONSTRUCTOR: se ejecuta al hacer new Socio(...) y rellena la ficha
	public Socio(String nombre, String apellidos, String telefono, int edad, String cuota) {
		this.nombre = nombre;        // this.nombre = el atributo; nombre = el parámetro
		this.apellidos = apellidos;
		this.telefono = telefono;
		this.edad = edad;
		this.cuota = cuota;
	}

	// Nombre + apellidos juntos
	public String nombreCompleto() {
		return nombre + " " + apellidos;
	}

	// Lo que se ve escrito cuando metemos el socio en un JComboBox
	@Override
	public String toString() {
		return nombreCompleto();
	}
}