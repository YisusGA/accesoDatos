package es.dam2.utilidades;

import java.io.InputStream;
import java.nio.file.Path;

import es.dam2.model.Alumno;
import tools.jackson.databind.ObjectMapper;

public class UtilidadesJson {

	public static Alumno leeAlumno(Path fichero) {

		ObjectMapper o = new ObjectMapper();

		return o.readValue(fichero.toFile(), Alumno.class);
	}

	public static Alumno leeAlumno(InputStream input) {

		ObjectMapper o = new ObjectMapper();

		return o.readValue(input, Alumno.class);
	}

}
