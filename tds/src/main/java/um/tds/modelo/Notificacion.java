package um.tds.modelo;

import java.time.LocalDateTime;

public class Notificacion {
    private long id;
    private LocalDateTime fechaHora;
    private String mensaje;
    private int importeAcumulado;

    public Notificacion(long id, LocalDateTime fechaHora, String mensaje, int importeAcumulado) {
        this.id = id;
        this.fechaHora = fechaHora;
        this.mensaje = mensaje;
        this.importeAcumulado = importeAcumulado;
    }

    public long getId() { return id; }
    public LocalDateTime getFechaHora() { return fechaHora; }
    public String getMensaje() { return mensaje; }
    public int getImporteAcumulado() { return importeAcumulado; }

    @Override
    public String toString() {
        return String.format("[%s] %s (Acumulado: %.2f €)", fechaHora, mensaje, importeAcumulado);
    }
}