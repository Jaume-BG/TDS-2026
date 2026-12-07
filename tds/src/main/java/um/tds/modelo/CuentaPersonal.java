package um.tds.modelo;

/** Cuenta de una persona. Hereda de Cuenta el registro y el borrado de sus gastos. */
public class CuentaPersonal extends Cuenta {

	public CuentaPersonal(String nombre) {
		super(nombre);
	}

	@Override
	protected boolean contabilizarGasto(Gasto gasto, Participante pagador) {
		// El titular asume el gasto entero, se pasa null como pagador.
		return pagador == null;
	}
}
