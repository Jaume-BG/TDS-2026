package um.tds.modelo;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

// Cuenta de un grupo. Para cada gasto una persona adelanta el dinero pagando el resto su parte.
public class CuentaCompartida extends Cuenta {
	private final List<Participante> participantes;
	// Patrón Estrategia para repartir a partes iguales o usar porcentajes.
	private EstrategiaReparto estrategia;

	public CuentaCompartida(String nombre, List<String> nombres) {
		super(nombre);
		if (nombres == null || nombres.size() < 2) {
			throw new IllegalArgumentException("Una cuenta compartida necesita al menos dos participantes");
		}
		
		Map<String, Participante> miembros = new LinkedHashMap<>();
		
		for (String nombreParticipante : nombres) {
			if (nombreParticipante == null || nombreParticipante.isBlank()) {
				throw new IllegalArgumentException("El nombre del participante es obligatorio");
			}
			
			String nombreLimpio = nombreParticipante.strip();
			if (miembros.containsKey(nombreLimpio)) {
				throw new IllegalArgumentException("Nombre de participante repetido: " + nombreLimpio);
			}
			
			miembros.put(nombreLimpio, new Participante(nombreLimpio));
		}
		// Al crear la cuenta se fija el grupo y se usa reparto equitativo.
		participantes = List.copyOf(miembros.values());
		usarRepartoEquitativo();
	}

	public List<Participante> getParticipantes() {
		return participantes;
	}

	public final void usarRepartoEquitativo() {
		estrategia = EstrategiaReparto.EQUITATIVA;
		// Repartimos 100 para mostrar el porcentaje de cada miembro. En los gastos todos pesan lo mismo.
		estrategia.repartir(100, participantes).forEach(Participante::fijarPorcentaje);
	}

	public void definirPorcentajes(Map<Participante, Double> porcentajes) {
		// Los nuevos porcentajes se aplican a los próximos gastos. Cada gasto anterior ya tiene su cuota.
		EstrategiaReparto.comprobarPorcentajes(participantes, porcentajes);
		porcentajes.forEach(Participante::fijarPorcentaje);
		estrategia = EstrategiaReparto.POR_PORCENTAJES;
	}

	// Tanto el importe del gasto como las cuotas que se consultan aquí están en euros.
	public Map<Participante, Double> calcularCuotas(double importeEnEuros) {
		return estrategia.repartir(importeEnEuros, participantes);
	}

	@Override
	protected boolean contabilizarGasto(Gasto gasto, Participante pagador) {
		// Solo puede adelantar el dinero alguien que pertenezca a esta cuenta.
		if (pagador == null || !participantes.contains(pagador)) {
			return false;
		}
		
		// Se guarda la cuota de cada miembro.
		Map<Participante, Double> cuotas = estrategia.repartir(gasto.getImporte(), participantes);
		cuotas.forEach((miembro, cuota) -> miembro.anotarGasto(gasto, cuota, miembro == pagador));
		
		return true;
	}

	@Override
	public int eliminarGasto(int id) {
		// Si Cuenta consigue borrar el gasto (resultado 0), se quitan también su pago y sus cuotas.
		int resultado = super.eliminarGasto(id);
		if (resultado == 0) {
			for (Participante miembro : participantes) {
				miembro.eliminarGasto(id);
			}
		}
		return resultado;
	}

	public Map<Participante, Double> consultarSaldos() {
		Map<Participante, Double> saldos = new LinkedHashMap<>();
		participantes.forEach(miembro -> saldos.put(miembro, miembro.calcularSaldo()));
		return Collections.unmodifiableMap(saldos);
	}
}
