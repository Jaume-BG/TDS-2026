package um.tds.modelo;

import java.time.LocalDateTime;

public class Notificacion {
	
	private int id;
	private LocalDateTime fechaHora;
	private String mensaje;
	private double importeAcumulado;
	private double limiteAplicado;
	
	public Notificacion(LocalDateTime fechaHora, String mensaje, double importeAcumulado, double limiteAplicado) {
		this.id;
		this.fechaHora = fechaHora;
		this.mensaje = mensaje;
		this.importeAcumulado = importeAcumulado;
		this.limiteAplicado = limiteAplicado;
	}

	public int getId() {
		return id;
	}

	public void setId(int id) {
		this.id = id;
	}

	public LocalDateTime getFechaHora() {
		return fechaHora;
	}

	public void setFechaHora(LocalDateTime fechaHora) {
		this.fechaHora = fechaHora;
	}

	public String getMensaje() {
		return mensaje;
	}

	public void setMensaje(String mensaje) {
		this.mensaje = mensaje;
	}

	public double getImporteAcumulado() {
		return importeAcumulado;
	}

	public void setImporteAcumulado(double importeAcumulado) {
		this.importeAcumulado = importeAcumulado;
	}

	public double getLimiteAplicado() {
		return limiteAplicado;
	}

	public void setLimiteAplicado(double limiteAplicado) {
		this.limiteAplicado = limiteAplicado;
	}
	

}
