package um.tds.modelo;

import java.time.LocalDate;
import java.time.temporal.TemporalAdjusters;

public class PeriodoMensual implements EstrategiaPeriodoAlerta {

    @Override
    public LocalDate inicioPeriodo(LocalDate fecha) {
        return fecha.with(TemporalAdjusters.firstDayOfMonth());
    }

    @Override
    public LocalDate finPeriodo(LocalDate fecha) {
        return fecha.with(TemporalAdjusters.lastDayOfMonth());
    }
}