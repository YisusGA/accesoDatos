package es.dam2.daoImpl;

import java.nio.file.Path;
import java.util.List;

import es.dam2.dao.AlumnoDao;
import es.dam2.model.Alumno;
import tools.jackson.core.type.TypeReference;
import tools.jackson.databind.ObjectMapper;

public class AlumnoDaoJson implements AlumnoDao {

	// Esta es la ruta donde se van a insertar los cambios. La carpeta datos es
	// donde se persisten los datos de alumnos
	static Path fileAlumnos = Path.of("C:\\Users\\jezu2\\Desktop\\ArchivosAppsWeb\\WEBAPP-JSON\\datos\\alumnos.json");

	@Override
	public void insertAlumno(Alumno a) {

		ObjectMapper o = new ObjectMapper();

		/*
		 * Si mi fichero json sólo tuviera un Alumno, y no necesitáramos una List, el
		 * segundo parámetro de readValue sería Alumno.class. Como nuestro json no es
		 * así, lo lógico sería pensar que hay que poner List<Alumno>.class. Pero esta
		 * clase no existe. Así que lo siguiente sería pensar que hay que poner
		 * List<T>.class. Pero T es un tipo genérico, y no nos permite hacerlo. Así que
		 * hay que crear una clase anónima de TypeReference parametrizada a
		 * List<Alumno>, que es lo que se ve aquí debajo
		 */
		List<Alumno> alumnos = o.readValue(fileAlumnos.toFile(), new TypeReference<List<Alumno>>() {
		});
		alumnos.add(a);

		o.writerWithDefaultPrettyPrinter().writeValue(fileAlumnos.toFile(), alumnos);
	}

	@Override
	public void updateAlumno(Alumno a) {
		// TODO
	}

}
