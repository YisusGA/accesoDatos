package es.ies.ad.modelo;

public class Tecnico {
	private final String id, tipo;
	private int carga;

	public Tecnico(String id, String tipo, int carga) {
		this.id = id;
		this.tipo = tipo;
		this.carga = carga;
	}

	public String getId() {
		return id;
	}

	public String getTipo() {
		return tipo;
	}

	public int getCarga() {
		return carga;
	}

	public void incrementarCarga() {
		carga++;
	}

	@Override
	public String toString() {
		return id + "(" + tipo + ", carga=" + carga + ")";
	}
}
