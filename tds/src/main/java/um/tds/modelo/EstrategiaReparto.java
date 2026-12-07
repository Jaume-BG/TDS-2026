package um.tds.modelo;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;


@FunctionalInterface
interface EstrategiaReparto {
	
	EstrategiaReparto EQUITATIVA = miembro -> 1;
	EstrategiaReparto POR_PORCENTAJES = Participante::getPorcentajeActual;

	// Las dos reglas de arriba implementan este método.
	double pesoDe(Participante miembro);

	// Las dos reglas usan el mismo cálculo para obtener la cuota de cada persona en euros.
	default Map<Participante, Double> repartir(double euros, List<Participante> miembros) {
		if (euros <= 0) {
			throw new IllegalArgumentException("El importe debe ser positivo");
		}
		// Quitamos los ceros finales para comprobar que el importe se puede expresar en céntimos.
		BigDecimal importe = BigDecimal.valueOf(euros).stripTrailingZeros();
		if (importe.scale() > 2) {
			throw new IllegalArgumentException("El importe debe tener como máximo dos decimales");
		}

		BigDecimal pesoTotal = BigDecimal.ZERO;
		for (Participante miembro : miembros) {
			pesoTotal = pesoTotal.add(BigDecimal.valueOf(pesoDe(miembro)));
		}
		
		Map<Participante, Double> cuotas = new LinkedHashMap<>();
		
		BigDecimal pesoAcumulado = BigDecimal.ZERO;
		BigDecimal importeRepartido = BigDecimal.ZERO;
		
		for (Participante miembro : miembros) {
			pesoAcumulado = pesoAcumulado.add(BigDecimal.valueOf(pesoDe(miembro)));
			
			BigDecimal totalHastaAqui = importe.multiply(pesoAcumulado).divide(pesoTotal, 2, RoundingMode.HALF_UP);
			BigDecimal cuota = totalHastaAqui.subtract(importeRepartido);
			
			cuotas.put(miembro, cuota.doubleValue());
			importeRepartido = totalHastaAqui;
		}
		return Collections.unmodifiableMap(cuotas);
	}

	// Antes de aplicar el reparto, cada miembro debe tener un porcentaje entre 0 y 100.
	static void comprobarPorcentajes(List<Participante> miembros, Map<Participante, Double> porcentajes) {
		if (porcentajes.size() != miembros.size()) {
			throw new IllegalArgumentException("Se necesita un porcentaje para cada participante");
		}
		
		// Sumamos con BigDecimal para comprobar que el total sea exactamente 100 aunque haya decimales.
		BigDecimal total = BigDecimal.ZERO;
		for (Participante miembro : miembros) {
			Double porcentaje = porcentajes.get(miembro);
			
			if (porcentaje < 0 || porcentaje > 100) {
				throw new IllegalArgumentException("Cada miembro debe tener un porcentaje entre 0 y 100");
			}
			
			total = total.add(BigDecimal.valueOf(porcentaje));
		}
		
		if (total.compareTo(BigDecimal.valueOf(100)) != 0) {
			throw new IllegalArgumentException("Los porcentajes deben sumar 100");
		}
	}
}
