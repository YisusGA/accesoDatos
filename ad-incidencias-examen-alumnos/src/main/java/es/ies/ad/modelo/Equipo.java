package es.ies.ad.modelo;

import java.util.Objects;

import jakarta.xml.bind.annotation.*;

@XmlAccessorType(XmlAccessType.FIELD)
public class Equipo {
	@XmlAttribute
	private String id;
	@XmlAttribute
	private boolean activo;
	private String nombre;
	private String tipo;

	public Equipo() {
	}
	
	

	public Equipo(String id) {
		this.id = id;
	}



	public String getId() {
		return id;
	}

	public boolean isActivo() {
		return activo;
	}

	public String getNombre() {
		return nombre;
	}

	public String getTipo() {
		return tipo;
	}

	@Override
	public int hashCode() {
		return Objects.hash(id);
	}

	@Override
	public boolean equals(Object obj) {
		if (this == obj)
			return true;
		if (obj == null)
			return false;
		if (getClass() != obj.getClass())
			return false;
		Equipo other = (Equipo) obj;
		return Objects.equals(id, other.id);
	}
}
