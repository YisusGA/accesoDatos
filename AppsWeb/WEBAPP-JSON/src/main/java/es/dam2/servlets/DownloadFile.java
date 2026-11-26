package es.dam2.servlets;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

/**
 * Este servlet proporciona la funcionalidad de descargar un fichero desde la ruta especificada más abajo
 */

@WebServlet("/download")
public class DownloadFile extends HttpServlet {

	private static final long serialVersionUID = 1L;

	// Esta es la ruta desde la que se descargará el fichero tras haber realizado
	// las modificaciones pertinentes y seleccionar el botón de descarga
	private static final Path RUTA_DESCARGA = Path.of("C:\\Users\\jezu2\\Desktop\\ArchivosAppsWeb\\WEBAPP-JSON\\datos");

	/*
	 * doGet se ejeuctará cuando la REQUEST que llame al servlet use el método GET
	 * Recibe un objeto HttpServletRequest con toda la info de la Request, y un
	 * objeto HttpServletResponse para añadir datos a esa response y añadirla al
	 * Request
	 */
	@Override
	protected void doGet(HttpServletRequest request, HttpServletResponse response)
			throws ServletException, IOException {

		String fileName = request.getParameter("file");

		if (fileName == null || fileName.isBlank()) {
			response.sendError(400, "Debe indicar un archivo");
			return;
		}

		Path archivo = RUTA_DESCARGA.resolve(fileName).normalize();

		if (!archivo.startsWith(RUTA_DESCARGA) || !Files.isRegularFile(archivo)) {
			response.sendError(404, "Archivo no encontrado");
			return;
		}

		String mimeType = getServletContext().getMimeType(fileName);

		response.setContentType(mimeType != null ? mimeType : "application/json");

		response.setHeader("Content-Disposition", "attachment; filename=\"" + archivo.getFileName() + "\"");

		response.setContentLengthLong(Files.size(archivo));

		try (InputStream in = Files.newInputStream(archivo)) {
			in.transferTo(response.getOutputStream());
		}
	}
}