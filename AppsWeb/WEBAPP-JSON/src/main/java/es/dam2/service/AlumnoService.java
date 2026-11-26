package es.dam2.service;

import es.dam2.dao.AlumnoDao;
import es.dam2.daoImpl.AlumnoDaoJson;
import es.dam2.model.Alumno;

public class AlumnoService {

	public void insertarAlumno(Alumno a) {
		AlumnoDao dao = new AlumnoDaoJson();
		dao.insertAlumno(a);
	}

}
