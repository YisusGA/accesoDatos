package es.dam2.servlet;

import java.io.IOException;
import java.util.List;
import es.dam2.exception.ServiceException;
import es.dam2.model.Producto;
import es.dam2.service.ProductoService;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import tools.jackson.core.type.TypeReference;
import tools.jackson.databind.ObjectMapper;

@WebServlet("/insert")
public class ProductoServlet extends HttpServlet {

	private static final long serialVersionUID = 1L;
	private final ProductoService service = new ProductoService();
	private final ObjectMapper mapper = new ObjectMapper();

	// Lo ideal es mandar los datos con Post y no con Get, porque es la forma ideal de mandar
	// datos, ya que viajan en el cuerpo de la petición. Y por tanto es la forma que se usa para actualizar datos
	// de una DB. Y si mandamos una petición POST y le damos otra vez, nos preguntará si de verdad queremos
	// volver a mandar los datos. Esta comprobación no se hace en una petición Get, pues no está pensada para
	// mandar datos a una DB. Al usar POST, mandaremos los datos en JSON en el cuerpo de la petición. No sólo es
	// más seguro (pues los datos no van expuestos en la URL) sino que permite mandar datos más complejos (como ficheros)gggggggggggggggggggggggggggggggg
	@Override
	protected void doPost(HttpServletRequest request, HttpServletResponse response)
			throws ServletException, IOException {

		try {
			List<Producto> productos = mapper.readValue(request.getInputStream(), new TypeReference<List<Producto>>() {
			});

			if (productos == null || productos.isEmpty()) {
				response.sendError(HttpServletResponse.SC_BAD_REQUEST, "No hay productos");
				return;
			}

			service.insertProductos(productos);

			response.setStatus(HttpServletResponse.SC_OK);

		} catch (ServiceException e) {
			response.sendError(HttpServletResponse.SC_INTERNAL_SERVER_ERROR, "Error al insertar los productos");
		}
	}
}
