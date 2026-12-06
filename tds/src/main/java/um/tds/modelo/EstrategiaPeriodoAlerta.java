package um.tds.modelo;

import java.time.LocalDate;

public interface EstrategiaPeriodoAlerta {
    LocalDate inicioPeriodo(LocalDate fecha);
    LocalDate finPeriodo(LocalDate fecha);
}
