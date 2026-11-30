package es.ies.ad.io;

import java.io.FileReader;
import java.io.IOException;
import java.nio.file.Path;
import java.util.List;
import java.util.Properties;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;

import es.ies.ad.modelo.CatalogoEquipos;
import es.ies.ad.modelo.Incidencia;
import jakarta.xml.bind.JAXBContext;
import jakarta.xml.bind.JAXBException;

public final class Lecturas {
	
	private Lecturas() {
	}

	public static CatalogoEquipos leerEquipos(Path ruta) throws JAXBException {
		
		JAXBContext ctx = JAXBContext.newInstance(CatalogoEquipos.class);
		return (CatalogoEquipos) ctx.createUnmarshaller().unmarshal(ruta.toFile());
	}

	public static ObjectMapper mapper() {
		return new ObjectMapper().registerModule(new JavaTimeModule());
	}

	public static List<Incidencia> leerIncidencias(Path ruta) throws IOException {
		return mapper().readValue(ruta.toFile(), new TypeReference<List<Incidencia>>() {
		});
	}

	public static Properties leerProperties(Path ruta) throws IOException {
		Properties p = new Properties();
		p.load(new FileReader(ruta.toFile()));
		return p;
	}
}
