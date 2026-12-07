package um.tds.modelo;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

/** Configuración inmutable de reparto. Los nombres identifican participantes. */
public final class RepartoGasto {
    private final Map<String, BigDecimal> pesos;

    private RepartoGasto(Map<String, BigDecimal> pesos) {
        this.pesos = Collections.unmodifiableMap(new LinkedHashMap<>(pesos));
    }

    public static RepartoGasto igualitario(Collection<String> participantes) {
        Map<String, BigDecimal> pesos = new LinkedHashMap<>();
        for (String participante : participantes) {
            validarParticipante(participante);
            if (pesos.putIfAbsent(participante, BigDecimal.ONE) != null) {
                throw new IllegalArgumentException("Participante duplicado: " + participante);
            }
        }
        if (pesos.isEmpty()) throw new IllegalArgumentException("Se necesita algún participante");
        return new RepartoGasto(pesos);
    }

    public static RepartoGasto porPorcentajes(Map<String, BigDecimal> porcentajes) {
        BigDecimal total = BigDecimal.ZERO;
        for (Map.Entry<String, BigDecimal> entrada : porcentajes.entrySet()) {
            validarParticipante(entrada.getKey());
            BigDecimal porcentaje = Objects.requireNonNull(entrada.getValue(), "Porcentaje obligatorio");
            if (porcentaje.signum() < 0) throw new IllegalArgumentException("Porcentaje negativo");
            total = total.add(porcentaje);
        }
        if (total.compareTo(new BigDecimal("100")) != 0) {
            throw new IllegalArgumentException("Los porcentajes deben sumar exactamente 100");
        }
        return new RepartoGasto(porcentajes);
    }

    private static void validarParticipante(String participante) {
        if (participante == null || participante.isBlank()) {
            throw new IllegalArgumentException("El participante debe tener un nombre");
        }
    }

    /** Reparte euros en céntimos; los restos mayores reciben los céntimos sobrantes.
     * En caso de empate se respeta el orden de entrada de los participantes.
     */
    public Map<String, BigDecimal> repartir(int importe) {
        if (importe <= 0) throw new IllegalArgumentException("El importe debe ser positivo");
        
        BigDecimal centimos = BigDecimal.valueOf(importe).movePointRight(2);
        BigDecimal totalPeso = pesos.values().stream().reduce(BigDecimal.ZERO, BigDecimal::add);
        
        Map<String, BigDecimal> cuotas = new LinkedHashMap<>();
        Map<String, BigDecimal> restos = new LinkedHashMap<>();
        
        long asignados = 0;
        
        for (Map.Entry<String, BigDecimal> entrada : pesos.entrySet()) {
            BigDecimal numerador = centimos.multiply(entrada.getValue());
            BigDecimal cuota = numerador.divide(totalPeso, 0, RoundingMode.DOWN);
            cuotas.put(entrada.getKey(), cuota.movePointLeft(2));
            restos.put(entrada.getKey(), numerador.remainder(totalPeso));
            asignados += cuota.longValueExact();
        }
        
        List<String> orden = new ArrayList<>(pesos.keySet());
        orden.sort((a, b) -> restos.get(b).compareTo(restos.get(a)));
        long sobrantes = centimos.longValueExact() - asignados;
        
        for (int i = 0; i < sobrantes; i++) {
            String participante = orden.get(i);
            cuotas.put(participante, cuotas.get(participante).add(new BigDecimal("0.01")));
        }
        return Collections.unmodifiableMap(cuotas);
    }
}
