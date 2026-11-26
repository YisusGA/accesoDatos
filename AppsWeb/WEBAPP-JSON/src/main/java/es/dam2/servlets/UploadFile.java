package es.dam2.servlets;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;

import es.dam2.service.AlumnoService;
import es.dam2.utilidades.UtilidadesJson;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.MultipartConfig;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.Part;

/**
 * @MultipartConfig
 * Annotation that may be specified on a Servlet class, indicating that instances of the Servlet expect 
 * requests that conform to the multipart/form-data MIME type. Servlets annotated with MultipartConfig
 * may retrieve the Part components of a given multipart/form-data request by calling getPart or getParts.
 */

/**
 * Este servlet proporciona la funcionalidad de subir un fichero a la ruta especificada más abajo
 */
@WebServlet("/upload")
@MultipartConfig
public class UploadFile extends HttpServlet {
	private static final long serialVersionUID = 1L;

	// El fichero que se escoja en el upload se va a subir a esta ruta, para luego
	// insertar los alumnos de ese fichero en el fichero de la carpeta datos
	private static final Path DIRECTORIO = Path.of("C:\\Users\\jezu2\\Desktop\\ArchivosAppsWeb\\WEBAPP-JSON\\archivos_servidor");

	private AlumnoService service = new AlumnoService();

	public UploadFile() {

	}

	protected void doGet(HttpServletRequest request, HttpServletResponse response)
			throws ServletException, IOException {

		response.getWriter().append("Te sirvo en: ").append(request.getContextPath());
	}

	// doPost se ejeuctará cuando la REQUEST que llame al servlet use el método POST
	protected void doPost(HttpServletRequest request, HttpServletResponse response)
			throws ServletException, IOException {

		// Recuperar el archivo enviado. file es el name que pusimos en el input del
		// index.html
		Part parte = request.getPart("file");

		// Obtener únicamente el nombre del archivo
		String nombre = parte.getSubmittedFileName();
		// Sustituimos todos los \\ por /
		nombre = nombre.replace('\\', '/');
		// Y pillamos una substring con lo que hay a continuación del último /, que es
		// básicamente el fichero
		nombre = nombre.substring(nombre.lastIndexOf('/') + 1);

		if (nombre.isBlank()) {
			response.sendError(400, "Nombre de archivo no válido");
			return;
		}

		Path destino = DIRECTORIO.resolve(nombre);

		/*
		 * Generamos un flujo de bytes desde el fichero y usamos el método Files.copy
		 * para copiar todo del origen al destino, reemplazando. Con Java.io, habría que
		 * hacer un bucle de lectura del fichero
		 */
		try (InputStream entrada = parte.getInputStream()) {
			Files.copy(entrada, destino, StandardCopyOption.REPLACE_EXISTING);
		}

		service.insertarAlumno(UtilidadesJson.leeAlumno(destino));

		// AQUÍ LO QUE SEA CON EL FICHERO destino SUBIDO...

		// Generar respuesta HTML
		response.setContentType("text/html;charset=UTF-8");

		// Construimos un html
		String html = """
				<!DOCTYPE html>
				<html lang="es">
				<head>
				    <meta charset="UTF-8">
				    <title>Descargar fichero</title>
				</head>
				<body>
				    <h1>Has insertado el alumno con éxito</h1>

				    <form action="download" method="get">
				        <input type="hidden" name="file" value="alumnos.json">
				        <input type="submit"
				               value="Descargar fichero JSON">
				    </form>
				</body>
				</html>
				""".formatted(nombre); // Nombre del fichero a descargar. Ella no tenía esto, ¿quitarlo?

		response.getWriter().print(html);
	}

}
