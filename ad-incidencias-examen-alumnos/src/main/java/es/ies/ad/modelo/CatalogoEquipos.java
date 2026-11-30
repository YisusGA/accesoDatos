package es.ies.ad.modelo;

import java.util.*;
import jakarta.xml.bind.annotation.*;

@XmlRootElement(name = "equipos")
@XmlAccessorType(XmlAccessType.FIELD)
public class CatalogoEquipos {
	@XmlElement(name = "equipo")
	private List<Equipo> equipos = new ArrayList<>();

	public CatalogoEquipos() {
	}

	public List<Equipo> getEquipos() {
		return equipos;
	}
}
