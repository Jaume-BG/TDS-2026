package um.tds.modelo;

import java.util.HashMap;
import java.util.Map;

// Representa a una persona del grupo y guarda la parte que le corresponde en cada gasto.
public final class Participante {
	private final String nombre;
	private double porcentajeActual;
	private final Map<Integer, Movimiento> movimientos = new HashMap<>();

	// Cada gasto deja un solo movimiento.
	// Los dos importes están en céntimos.
	private static final class Movimiento {
		final long adelantado;
		final long cuota;

		Movimiento(long adelantado, long cuota) {
			this.adelantado = adelantado;
			this.cuota = cuota;
		}
	}

	Participante(String nombre) {
		this.nombre = nombre;
	}

	public String getNombre() {
		return nombre;
	}

	@Override
	public String toString() {
		return nombre;
	}

	public double getPorcentajeActual() {
		return porcentajeActual;
	}

	void fijarPorcentaje(double porcentaje) {
		porcentajeActual = porcentaje;
	}

	void anotarGasto(Gasto gasto, double cuota, boolean haPagado) {
		long adelantado = 0;
		if (haPagado) {
			adelantado = gasto.getImporte() * 100L;
		}
		movimientos.put(gasto.getId(), new Movimiento(adelantado, Math.round(cuota * 100)));
	}

	void eliminarGasto(int id) {
		movimientos.remove(id);
	}

	public boolean haPagado(int idGasto) {
		Movimiento movimiento = movimientos.get(idGasto);
		
		return movimiento != null && movimiento.adelantado > 0;
	}

	// Devuelve en euros la cuota que se le asignó al registrar el gasto.
	// Si el gasto no está en su historial, devuelve null.
	public Double cuotaDelGasto(int idGasto) {
		Movimiento movimiento = movimientos.get(idGasto);
		if (movimiento == null) {
			return null;
		}
		return movimiento.cuota / 100.0;
	}

	// Si el saldo es positivo, el grupo le debe dinero.
	public double calcularSaldo() {
		long saldoEnCentimos = 0;
		for (Movimiento movimiento : movimientos.values()) {
			saldoEnCentimos = Math.addExact(saldoEnCentimos, movimiento.adelantado - movimiento.cuota);
		}
		
		return saldoEnCentimos / 100.0;
	}
}
