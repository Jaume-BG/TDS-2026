package um.tds.controlador;

import java.util.List;

import javafx.collections.FXCollections;
import javafx.collections.ListChangeListener;
import javafx.collections.ObservableList;
import um.tds.modelo.Gasto;
import um.tds.modelo.Notificacion;
import um.tds.modelo.Alerta;

public class GestorObservadorAlertas {

    private final ObservableList<Gasto> gastosObservables;
    private final List<Alerta> alertasActivas;
    private final ObservableList<Notificacion> bandejaNotificaciones;

    public GestorObservadorAlertas(ObservableList<Gasto> gastosObservables, List<Alerta> alertasActivas) {
        this.gastosObservables = gastosObservables;
        this.alertasActivas = alertasActivas;
        this.bandejaNotificaciones = FXCollections.observableArrayList();
        inicializarObservadores();
    }

    private void inicializarObservadores() {
        // 1. Observa cambios en la lista de gastos (alta o actualización)
        gastosObservables.addListener((ListChangeListener<Gasto>) cambio -> {
            boolean requiereEvaluacion = false;
            while (cambio.next()) {
                if (cambio.wasAdded() || cambio.wasUpdated()) {
                    requiereEvaluacion = true;
                }
            }
            if (requiereEvaluacion) {
                for (Alerta alerta : alertasActivas) {
                    alerta.evaluar(gastosObservables);
                }
            }
        });

        // 2. Observa el historial de cada alerta para alimentar la vista/controlador JavaFX
        for (Alerta alerta : alertasActivas) {
            ObservableList<Notificacion> historialObservable = obtenerHistorialObservable(alerta);
            historialObservable.addListener((ListChangeListener<Notificacion>) cambio -> {
                while (cambio.next()) {
                    if (cambio.wasAdded()) {
                        bandejaNotificaciones.addAll(cambio.getAddedSubList());
                        // Aquí el controlador JavaFX puede lanzar un Alert/Toast en pantalla
                    }
                }
            });
        }
    }

    @SuppressWarnings("unchecked")
    private ObservableList<Notificacion> obtenerHistorialObservable(Alerta alerta) {
        List<Notificacion> historial = alerta.getHistorial();
        if (historial instanceof ObservableList<?>) {
            return (ObservableList<Notificacion>) historial;
        }
        ObservableList<Notificacion> historialObservable = historial != null
                ? FXCollections.observableArrayList(historial)
                : FXCollections.observableArrayList();
        alerta.setHistorial(historialObservable);
        return historialObservable;
    }

    public ObservableList<Notificacion> getBandejaNotificaciones() {
        return bandejaNotificaciones;
    }
}