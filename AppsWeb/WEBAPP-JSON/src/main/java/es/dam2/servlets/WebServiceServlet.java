package es.dam2.servlets;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

import es.dam2.model.Alumno;
import es.dam2.service.AlumnoService;
import es.dam2.utilidades.UtilidadesJson;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

/**
 * Este servlet proporciona la funcionalidad de insertar un alumno desde el
 * fichero que se escoga al escoger insertar alumno y elegir un fichero con un
 * alumno. Se inserta en el fichero de la ruta que hay debajo
 */
@WebServlet("/insertaAlumno")
public class WebServiceServlet extends HttpServlet {
	private static final long serialVersionUID = 1L;

	private AlumnoService service = new AlumnoService();

	public WebServiceServlet() {
		// TODO Auto-generated constructor stub
	}

	protected void doGet(HttpServletRequest request, HttpServletResponse response)
			throws ServletException, IOException {

		response.getWriter().append("Served at: ").append(request.getContextPath());
	}

	protected void doPost(HttpServletRequest request, HttpServletResponse response)
			throws ServletException, IOException {

		Alumno a = UtilidadesJson.leeAlumno(request.getInputStream());

		service.insertarAlumno(a);

		response.setContentType("application/json;charset=UTF-8");
		Path ruta = Path.of("C:\\Users\\jezu2\\Desktop\\ArchivosAppsWeb\\WEBAPP-JSON\\datos\\alumnos.json");

		Files.copy(ruta, response.getOutputStream());
	}

}
