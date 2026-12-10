package App;

// Una reserva: qué socio, qué actividad, qué día y cuántas plazas.
public class Reserva {

	Socio socio;
	Actividad actividad;
	String dia;
	int plazas;

	public Reserva(Socio socio, Actividad actividad, String dia, int plazas) {
		this.socio = socio;
		this.actividad = actividad;
		this.dia = dia;
		this.plazas = plazas;
	}
}