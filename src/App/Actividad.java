package App;

// Una actividad del gimnasio con su aforo máximo.
public class Actividad {

	String nombre;
	int aforo;      // plazas máximas

	public Actividad(String nombre, int aforo) {
		this.nombre = nombre;
		this.aforo = aforo;
	}

	// Suma las plazas de todas las reservas de ESTA actividad
	public int plazasOcupadas() {
		int total = 0;
		for (Reserva r : SportJaime.reservas) {   
			if (r.actividad == this) {              
				total = total + r.plazas;
			}
		}
		return total;
	}

	// Plazas que quedan libres
	public int plazasLibres() {
		return aforo - plazasOcupadas();
	}

	@Override
	public String toString() {
		return nombre;
	}
}