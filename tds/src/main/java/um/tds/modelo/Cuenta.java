package um.tds.modelo;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;


public abstract class Cuenta {

	//ATRIBUTOS
	private final String nombre;
	private final Map<Integer, Gasto> lista_gastos = new HashMap<>();
	private final ArrayList<Alerta> lista_alertas = new ArrayList<>();

	//CONSTRUCTOR
	protected Cuenta(String nombre) {
		this.nombre = nombre;
	}

	//GETTERS
	public String getNombre() {
		return nombre;
	}

	//FUNCIONALIDAD
	// En la cuenta personal basta con pasar el gasto. El pagador solo se indica en una compartida.
	public final int registrarGasto(Gasto gasto) {
		return registrarGasto(gasto, null);
	}

	// Método Plantilla. Devuelve 0 si se registra el gasto y 1 si se rechaza.
	public final int registrarGasto(Gasto gasto, Participante pagador) {
		if (gasto == null || gasto.getImporte() <= 0 || lista_gastos.containsKey(gasto.getId())) {
			return 1;
		}

		// Cada tipo de cuenta contabiliza el gasto a su manera antes de guardarlo.
		if (!contabilizarGasto(gasto, pagador)) {
			return 1;
		}
		lista_gastos.put(gasto.getId(), gasto);
		return 0;
	}

	protected abstract boolean contabilizarGasto(Gasto gasto, Participante pagador);

	public int eliminarGasto(int id) {
		if (lista_gastos.containsKey(id)) {
			lista_gastos.remove(id);
			return 0;
		}
		return 1;
	}
	
	public Map<Integer, Gasto> obtenerGastos() {
		// Desde fuera se pueden consultar los gastos.
		return Collections.unmodifiableMap(lista_gastos);
	}
}
