package um.tds.modelo;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;

/** Un gasto con pagador y una fotografía inmutable del reparto aplicado. */
public final class GastoCompartido extends Gasto {
    private final String pagador;
    private final Map<String, BigDecimal> reparto;

    public GastoCompartido(int id, int importe, LocalDate fecha, String concepto,
                           Categoria categoria, String pagador, RepartoGasto reparto) {
        super(id, importe, fecha, concepto, categoria);
        this.reparto = Objects.requireNonNull(reparto, "Reparto obligatorio").repartir(importe);
        if (pagador == null || !this.reparto.containsKey(pagador)) {
            throw new IllegalArgumentException("El pagador debe participar en el reparto");
        }
        this.pagador = pagador;
    }

    public String getPagador() { return pagador; }

    public Map<String, BigDecimal> getReparto() { return reparto; }

    /** Saldo positivo: debe recibir dinero; negativo: debe pagar. */
    public Map<String, BigDecimal> calcularSaldos() {
        Map<String, BigDecimal> saldos = new LinkedHashMap<>();
        reparto.forEach((participante, cuota) -> saldos.put(participante, cuota.negate()));
        saldos.put(pagador, saldos.get(pagador).add(BigDecimal.valueOf(getImporte())));
        return Collections.unmodifiableMap(saldos);
    }
}
