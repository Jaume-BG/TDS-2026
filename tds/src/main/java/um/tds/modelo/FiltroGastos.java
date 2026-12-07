package um.tds.modelo;

import java.time.LocalDate;
import java.time.YearMonth;
import java.util.Collection;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.function.Predicate;
import java.util.stream.Collectors;

/** Combina meses, intervalo inclusivo y categorías mediante AND. */
public final class FiltroGastos implements Predicate<Gasto> {
    private final Set<YearMonth> meses;
    private final LocalDate desde;
    private final LocalDate hasta;
    private final Set<Categoria> categorias;

    /** Un filtro vacío admite todos los gastos. */
    public FiltroGastos() {
        this(Set.of(), null, null, Set.of());
    }

    /** Colecciones vacías y extremos nulos significan ausencia de restricción. */
    public FiltroGastos(Set<YearMonth> meses, LocalDate desde, LocalDate hasta,
                        Set<Categoria> categorias) {
        if (desde != null && hasta != null && desde.isAfter(hasta)) {
            throw new IllegalArgumentException("La fecha inicial no puede ser posterior a la final");
        }
        this.meses = Set.copyOf(meses);
        this.desde = desde;
        this.hasta = hasta;
        this.categorias = Set.copyOf(categorias);
    }

    @Override
    public boolean test(Gasto gasto) {
        Objects.requireNonNull(gasto, "El gasto es obligatorio");
        LocalDate fecha = gasto.getFecha();
        if ((!meses.isEmpty() || desde != null || hasta != null) && fecha == null) {
            return false;
        }
        return (meses.isEmpty() || meses.contains(YearMonth.from(fecha)))
                && (desde == null || !fecha.isBefore(desde))
                && (hasta == null || !fecha.isAfter(hasta))
                && (categorias.isEmpty() || categorias.stream()
                    .anyMatch(c -> c == gasto.getCategoria()));
    }

    public List<Gasto> aplicar(Collection<? extends Gasto> gastos) {
        return gastos.stream().filter(this).collect(Collectors.toList());
    }
}
