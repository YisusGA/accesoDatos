package es.ies.ad.modelo;

import java.time.LocalDate;

public class Incidencia {
	private int id;
	private String equipoId;
	private int prioridad;
	private LocalDate fecha;
	private String estado;
	private String tecnicoId;

	public Incidencia() {
	}

	public Incidencia(int id, String equipoId, int prioridad, LocalDate fecha, String estado, String tecnicoId) {
		this.id = id;
		this.equipoId = equipoId;
		this.prioridad = prioridad;
		this.fecha = fecha;
		this.estado = estado;
		this.tecnicoId = tecnicoId;
	}

	public int getId() {
		return id;
	}

	public void setId(int x) {
		id = x;
	}

	public String getEquipoId() {
		return equipoId;
	}

	public void setEquipoId(String x) {
		equipoId = x;
	}

	public int getPrioridad() {
		return prioridad;
	}

	public void setPrioridad(int x) {
		prioridad = x;
	}

	public LocalDate getFecha() {
		return fecha;
	}

	public void setFecha(LocalDate x) {
		fecha = x;
	}

	public String getEstado() {
		return estado;
	}

	public void setEstado(String x) {
		estado = x;
	}

	public String getTecnicoId() {
		return tecnicoId;
	}

	public void setTecnicoId(String x) {
		tecnicoId = x;
	}

	@Override
	public String toString() {
		return id + " [" + equipoId + ", prioridad=" + prioridad + ", estado=" + estado + ", tecnico=" + tecnicoId
				+ "]";
	}
}
