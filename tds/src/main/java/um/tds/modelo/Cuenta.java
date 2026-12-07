package um.tds.modelo;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

public class Cuenta {
	
	//ATRIBUTOS
	private String nombre;
	private HashMap<Integer, Gasto> lista_gastos;
	private ArrayList<Alerta> lista_alertas;
	
	
	//CONSTRUCTOR
	public Cuenta(String nombre) {
		this.nombre = nombre;
		lista_gastos = new HashMap<>();
		lista_alertas = new ArrayList<>();
	}


	//GETTERS
	public String getNombre() {
		return nombre;
	}
	
	
	//FUNCIONALIDAD
	public int registrarGasto(Gasto gasto) {
		//Caso de exito
		if(lista_gastos.put(gasto.getId(), gasto) != null) {
			return 0;
		}
		
		//Caso de fallo
		return 1;
	}
	
	public int eliminarGasto(long id) {
		//Caso de exito
		if(lista_gastos.remove(id) != null) return 0;
		
		//Caso de fallo
		return 1;
	}
	
	public Map <Integer, Gasto> obtenerGastos() {
		return Collections.unmodifiableMap(lista_gastos);
	}

		public List<Gasto> filtrarGastos(FiltroGastos filtro) {
		return filtro.aplicar(lista_gastos.values());
	}

	/** Se recalculan a partir de los gastos actuales, incluyendo altas y bajas. */
	public Map<String, BigDecimal> obtenerSaldosCompartidos() {
		Map<String, BigDecimal> saldos = new LinkedHashMap<>();
		for (Gasto gasto : lista_gastos.values()) {
			if (gasto instanceof GastoCompartido) {
				((GastoCompartido) gasto).calcularSaldos().forEach(
						(participante, saldo) -> saldos.merge(participante, saldo, BigDecimal::add));
			}
		}
		return Collections.unmodifiableMap(saldos);
	}
	
	
	
}
