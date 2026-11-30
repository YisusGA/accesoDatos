package es.ies.ad.io;

import java.io.IOException;
import java.nio.file.Path;
import java.util.List;
import es.ies.ad.modelo.Incidencia;

public class GuardadoJson {
	
	public void guardarSeguro(Path destino, List<Incidencia> datos) throws IOException {
		Lecturas.mapper().writerWithDefaultPrettyPrinter().writeValue(destino.toFile(), datos);
	}
}
