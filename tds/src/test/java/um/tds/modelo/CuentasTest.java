package um.tds.modelo;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import org.junit.jupiter.api.Test;

class CuentasTest {
	private final CuentaCompartida grupo = new CuentaCompartida("Viaje", List.of("Raquel", "Luis", "María"));
	private final Participante raquel = grupo.getParticipantes().get(0);
	private final Participante luis = grupo.getParticipantes().get(1);
	private final Participante maria = grupo.getParticipantes().get(2);

	private Gasto gasto(int id, int euros) {
		return new Gasto(id, euros, LocalDate.of(2026, 12, 7), "Comida", new Categoria("Alimentación"));
	}

	private void comprobarSaldos(double saldoRaquel, double saldoLuis, double saldoMaria) {
		Map<Participante, Double> esperados = Map.of(raquel, saldoRaquel, luis, saldoLuis, maria, saldoMaria);
		assertEquals(esperados, grupo.consultarSaldos());
	}

	@Test
	void laCuentaPersonalRegistraUnaVezYEliminaPorId() {
		Cuenta personal = new CuentaPersonal("Personal");
		Gasto compra = gasto(7, 4);
		assertEquals(0, personal.registrarGasto(compra));
		assertEquals(1, personal.registrarGasto(gasto(7, 90)));
		assertSame(compra, personal.obtenerGastos().get(7));
		assertEquals(1, personal.eliminarGasto(8));
		assertThrows(UnsupportedOperationException.class, () -> personal.obtenerGastos().clear());
		assertEquals(0, personal.eliminarGasto(compra.getId()));
		assertEquals(1, personal.eliminarGasto(compra.getId()));
		assertTrue(personal.obtenerGastos().isEmpty());
	}

	@Test
	void elGrupoDelEnunciadoDescuentaLaCuotaDelPropioPagador() {
		comprobarSaldos(0, 0, 0);
		assertEquals(0, grupo.registrarGasto(gasto(1, 30), raquel));
		comprobarSaldos(20, -10, -10);
		assertEquals(0, grupo.registrarGasto(gasto(2, 9), luis));
		comprobarSaldos(17, -4, -13);
		assertTrue(luis.haPagado(2));
		assertFalse(raquel.haPagado(2));
	}

	@Test
	void cambiarPorcentajesYBorrarUnGastoRespetaLasCuotasOriginales() {
		grupo.registrarGasto(gasto(1, 30), raquel);
		grupo.definirPorcentajes(Map.of(raquel, 40.0, luis, 30.0, maria, 30.0));
		grupo.registrarGasto(gasto(2, 10), luis);
		comprobarSaldos(16, -3, -13);
		assertEquals(10.0, raquel.cuotaDelGasto(1));
		assertEquals(0, grupo.eliminarGasto(1));
		comprobarSaldos(-4, 7, -3);
		assertNull(raquel.cuotaDelGasto(1));
		assertFalse(raquel.haPagado(1));
		grupo.usarRepartoEquitativo();
		grupo.registrarGasto(gasto(1, 9), maria);
		comprobarSaldos(-7, 4, 3);
	}

	@Test
	void reparteTodosLosCentimosYRespetaUnPorcentajeCero() {
		assertEquals(100.0, grupo.calcularCuotas(300).get(raquel));
		assertEquals(Map.of(raquel, 1.50, luis, 1.50, maria, 1.50), grupo.calcularCuotas(4.50));
		assertThrows(IllegalArgumentException.class, () -> grupo.calcularCuotas(0.001));
		assertThrows(IllegalArgumentException.class, () -> grupo.calcularCuotas(Double.POSITIVE_INFINITY));
		grupo.registrarGasto(gasto(1, 1), raquel);
		comprobarSaldos(0.67, -0.34, -0.33);
		assertEquals(0.34, luis.cuotaDelGasto(1));
		grupo.definirPorcentajes(Map.of(raquel, 0.0, luis, 50.5, maria, 49.5));
		Map<Participante, Double> cuotas = grupo.calcularCuotas(0.01);
		assertEquals(0.0, cuotas.get(raquel));
		assertEquals(0.01, cuotas.get(luis));
		assertEquals(0.0, cuotas.get(maria));
		grupo.registrarGasto(gasto(2, 2), raquel);
		comprobarSaldos(2.67, -1.35, -1.32);
		assertEquals(0.0, raquel.cuotaDelGasto(2));
	}

	@Test
	void losPorcentajesInvalidosConservanLaReglaAnterior() {
		grupo.definirPorcentajes(Map.of(raquel, 0.0, luis, 10.0, maria, 90.0));
		Map<Participante, Double> original = grupo.calcularCuotas(10);
		assertThrows(IllegalArgumentException.class, () -> grupo.definirPorcentajes(Map.of(
				raquel, 10.0, luis, 10.0, maria, 1.0)));
		assertThrows(IllegalArgumentException.class, () -> grupo.definirPorcentajes(Map.of(
				raquel, 101.0, luis, -1.0, maria, 0.0)));
		assertThrows(IllegalArgumentException.class, () -> grupo.definirPorcentajes(Map.of(raquel, 10.0)));
		Participante invitado = new CuentaCompartida("Piso", List.of("Raquel", "Luis")).getParticipantes().get(0);
		assertThrows(IllegalArgumentException.class, () -> grupo.definirPorcentajes(Map.of(
				invitado, 0.0, luis, 10.0, maria, 90.0)));
		assertThrows(IllegalArgumentException.class, () -> grupo.definirPorcentajes(Map.of(
				raquel, Double.NaN, luis, 10.0, maria, 90.0)));
		assertEquals(original, grupo.calcularCuotas(10));
	}

	@Test
	void losPorcentajesDecimalesDebenSumarExactamenteCien() {
		Map<Participante, Double> porcentajes = Map.of(raquel, 16.85, luis, 48.7, maria, 34.45);
		grupo.definirPorcentajes(porcentajes);
		assertEquals(porcentajes, grupo.calcularCuotas(100));
		assertThrows(IllegalArgumentException.class, () -> grupo.definirPorcentajes(
				Map.of(raquel, 16.85, luis, 48.7, maria, Math.nextUp(34.45))));
		grupo.definirPorcentajes(Map.of(raquel, 33.333, luis, 33.333, maria, 33.334));
		assertEquals(333.34, grupo.calcularCuotas(1000).get(maria));
	}

	@Test
	void seComputanLosCentimosDeUnGastoGrandeSinDesbordarUnInt() {
		grupo.definirPorcentajes(Map.of(raquel, 0.0, luis, 100.0, maria, 0.0));
		assertEquals(0, grupo.registrarGasto(gasto(1, Integer.MAX_VALUE), raquel));
		comprobarSaldos(Integer.MAX_VALUE, -Integer.MAX_VALUE, 0);
		assertEquals(0, grupo.eliminarGasto(1));
		comprobarSaldos(0, 0, 0);
	}

	@Test
	void losGastosRechazadosNoAlteranElHistorialNiLosSaldos() {
		Cuenta otraCuenta = new CuentaPersonal("Personal");
		Participante otraRaquel = new CuentaCompartida("Piso", List.of("Raquel", "Luis")).getParticipantes().get(0);
		Cuenta cuenta = grupo;
		assertEquals(1, cuenta.registrarGasto(gasto(1, 30)));
		assertEquals(1, cuenta.registrarGasto(gasto(1, 30), otraRaquel));
		assertEquals(1, otraCuenta.registrarGasto(gasto(1, 30), raquel));
		assertEquals(1, cuenta.registrarGasto(gasto(1, 0), raquel));
		assertEquals(0, cuenta.registrarGasto(gasto(1, 30), raquel));
		assertEquals(1, cuenta.registrarGasto(gasto(1, 60), luis));
		assertEquals(1, cuenta.eliminarGasto(99));
		assertEquals(1, cuenta.obtenerGastos().size());
		assertFalse(luis.haPagado(1));
		comprobarSaldos(20, -10, -10);
	}

	@Test
	void losMiembrosQuedanFijadosAlCrearLaCuenta() {
		List<String> nombres = new ArrayList<>(List.of(" Ana ", "Bea"));
		CuentaCompartida piso = new CuentaCompartida("Piso", nombres);
		nombres.clear();
		assertEquals(2, piso.getParticipantes().size());
		assertEquals("Ana", piso.getParticipantes().get(0).getNombre());
		assertThrows(UnsupportedOperationException.class, () -> piso.getParticipantes().clear());
		assertThrows(IllegalArgumentException.class, () -> new CuentaCompartida("Piso", List.of("Ana")));
		assertThrows(IllegalArgumentException.class, () -> new CuentaCompartida("Piso", List.of("Ana", " Ana ")));
		assertThrows(IllegalArgumentException.class, () -> new CuentaCompartida("Piso", List.of("Ana", " ")));
	}
}
