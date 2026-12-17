package es.dam2.servlet;

import java.io.IOException;
import java.util.List;

import org.apache.logging.log4j.Logger;
import org.apache.logging.log4j.LogManager;

import es.dam2.exception.ServiceException;
import es.dam2.model.Producto;
import es.dam2.service.ProductoService;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import tools.jackson.core.JacksonException;
import tools.jackson.core.type.TypeReference;
import tools.jackson.databind.ObjectMapper;

/*
* Este servlet se podría considerar un microservicio: es un programita que está escuchando en un servidor a la espera 
* de que alguien solicite su servicio. Y cuando se lo solicitan, lo sirve. La idea es que un servlet (microservicio) 
* haga una operación lo más sencilla posible. Una app web se servirá de apps distribuidas (servlets o microservicios 
* que corren en diferentes servidores) para realizar las diferentes operaciones que necesita
*/

/*
 * Llamaremos a este servlet con /productos al final de la URL. Si hacemos una petición POST (metiendo el contenido en el cuerpo), 
 * se lanzará el método doPost. Y si hacemos una petición GET (metiendo el contenido en la URL), se lanzará el método doGet. Si el 
 * servlet se hubiera mapeado con @WebServlet("/productos") (que era lo que teníamos al principio) y hacemos un GET a 
 * http://localhost:8080/Tienda-JDBC/productos?id=10, el método doGet podría leer ese id y usarlo para buscar un producto. Pero como 
 * un servlet solo ofrece un método doGet y un método doPost, si queremos que doGet y doPost puedan hacer más de una cosa, lo suyo es 
 * mapearlo con @WebServlet("/productos/*"), que admite cualquier patrón en el lugar del *. En función de lo que pongamos, llamamos 
 * a diferentes métodos, y usamos los parámetros que pasemos en la query de la request (los parámetros que van tras la "?", como "?id=10") 
 * para realizar esas consultas. Esto está explicado y se ve en funcionamiento más abajo, en los métodos doGet y doPost del servlet
 * Ver info más detallada en https://1drv.ms/w/c/708be07e6df2c1d8/IQDPu6MXzw7aQr6_8sl3r1_fAavsAvnN73Et4_QFn0A_6m4?e=B53D15
 */

@WebServlet("/productos/*")
public class ProductoServlet extends HttpServlet {

	private static final long serialVersionUID = 1L;
	private final ProductoService service = new ProductoService();
	private final ObjectMapper mapper = new ObjectMapper();
	private static final Logger logger = LogManager.getLogger(ProductoServlet.class);

	/*
	 * Lo ideal es mandar los datos con Post y no con Get, porque es la forma ideal de mandar datos, ya que viajan en el cuerpo de la petición. Y por
	 * tanto es la forma que se usa para actualizar datos de una DB. Y si mandamos una petición POST y le damos otra vez a enviar, nos preguntará si de
	 * verdad queremos volver a mandar los datos. Esta comprobación no se hace en una petición Get, pues no está pensada para mandar datos a una DB. Al
	 * usar POST, mandaremos los datos en JSON en el cuerpo de la petición. No sólo es más seguro (pues los datos no van expuestos en la URL) sino que
	 * permite mandar datos más complejos (como ficheros)
	 */
	@Override
	protected void doPost(HttpServletRequest request, HttpServletResponse response) {

		String pathInfo = request.getPathInfo();

		try {
			if (pathInfo != null && !pathInfo.equals("/")) {
				String pathInfoRequest = pathInfo.substring(1);

				if (pathInfoRequest.equalsIgnoreCase("insert")) {
					insertarProductos(request, response);

				} else if (pathInfoRequest.equalsIgnoreCase("update")) {
					modificarProducto(request, response);
				}
			} else {

			}
		} catch (IOException e) {
			logger.error("Error en el envío del mensaje de error en la respuesta");
		}
	}

	/*
	 * Al hacer la petición desde Postman, tiene que ser una petición GET que tenga la id en la propia URL, y el cuerpo en este caso debe estar vacío. Un
	 * ejemplo de consulta tal y como está mapeado actualmente el servlet sería http://localhost:8080/Tienda-JDBC/productos/get?id=10
	 */
	@Override
	protected void doGet(HttpServletRequest request, HttpServletResponse response) {

		/*
		 * HttpServletRequest.getPathInfo() devuelve lo que hay a continuación de productos en la petición (request) Http, es decir "/" y lo que haya a
		 * continuación (sin incluir la query "?"). Por ejemplo, si hago la petición http://localhost:8080/Tienda-JDBC/productos/10, pathInfo será "/10". Si
		 * hago la petición http://localhost:8080/Tienda-JDBC/productos/, pathInfo será "/". Si hago la petición http://localhost:8080/Tienda-JDBC/productos,
		 * pathInfo será null. Y si hago la petición http://localhost:8080/Tienda-JDBC/productos/get?id=10, pathInfo será /get (no incluye la query)
		 */
		String pathInfo = request.getPathInfo();
		// Descomentar esto para ver por consola lo que devuelve HttpServletRequest.getPathInfo()
//			System.out.println(pathInfo);

		/*
		 * Al advertir que la respuesta va serializada en formato json, el receptor puede deserializarla y mostrarla en formato de json, lo cual hace que sea
		 * mucho más legible de partida, y que pueda ser además procesada de manera mucho más sencilla (para cargar cada elemento en el campo que toque, por
		 * ejemplo)
		 */
		response.setContentType("application/json");
		response.setCharacterEncoding("UTF-8");

		try {
			if (pathInfo == null || pathInfo.equals("/")) {
				recuperarProductos(response);
			} else {
				// Esto va a devolver lo que haya a continuación del "/", que debería ser "get" o "delete" para hacer algo. No incluye la query (lo que hay tras la ?)
				String tipoGet = pathInfo.substring(1);
				// Esto devuelve el parámetro asociado a la query (lo que hay a continuación de la "?", que debería ser id=x, donde x debería ser una String que
				// representa un int)
				String parametroGet = request.getParameter("id");
				switch (tipoGet) {
				case "get" -> recuperarProducto(parametroGet, response);
				case "delete" -> eliminarProducto(parametroGet, response);
				default -> response.sendError(HttpServletResponse.SC_NOT_FOUND, "Operación no válida: " + tipoGet);
				}
			}
		} catch (IOException e) {
			logger.error("Error en el envío del mensaje de error en la respuesta");
		}
	}

	// Métodos privados auxiliares que usa el servlet para procesar datos y no sobrecargar los métodos doGet y doPost

	// Usado en el doPost, recibiendo la lista de productos en el cuerpo de la petición POST
	private void insertarProductos(HttpServletRequest request, HttpServletResponse response) throws IOException {
		try {
			// request.getInputStream() saca el cuerpo de la request. Y eso será un json que tendrá una List<Producto>,
			// que se lee con el ObjectMapper de Jackson
			List<Producto> productos = mapper.readValue(request.getInputStream(), new TypeReference<List<Producto>>() {
			});

			if (productos != null && !productos.isEmpty()) {
				service.insertProductos(productos);
				// Importante poner el status antes de escribir, porque si no, se cierra el stream al terminar de escribir y no se puede poner el status en la
				// respuesta
				response.setStatus(HttpServletResponse.SC_OK);
				mapper.writeValue(response.getOutputStream(), "Se insertaron todos los productos correctamente");
			} else {
				response.sendError(HttpServletResponse.SC_BAD_REQUEST, "No hay productos");
			}

		} catch (ServiceException e) {
			response.sendError(HttpServletResponse.SC_INTERNAL_SERVER_ERROR, "Error al procesar la petición");
		}
	}

	// Usado en el doPost, recibiendo el Producto en el cuerpo de la petición POST
	private void modificarProducto(HttpServletRequest request, HttpServletResponse response) throws IOException {
		try {
			Producto producto = mapper.readValue(request.getInputStream(), Producto.class);

			if (producto != null) {
				System.out.println(producto);
				int productosActualizados = service.update(producto);
				if (productosActualizados > 0) {
					response.setStatus(HttpServletResponse.SC_OK);
					mapper.writeValue(response.getOutputStream(), "Se actualizaron todos los productos correctamente");
				} else {
					response.sendError(HttpServletResponse.SC_NOT_FOUND, "No se actualizó ningún producto");
				}
			}
		} catch (ServiceException e) {
			response.sendError(HttpServletResponse.SC_INTERNAL_SERVER_ERROR, "Error al procesar la petición");
		}
	}

	// Usado en el doGet, cuando la petición GET lleva get tras producto/
	private void recuperarProductos(HttpServletResponse response) throws IOException {
		try {
			List<Producto> productos = service.getAll();
			response.setStatus(HttpServletResponse.SC_OK);
			mapper.writeValue(response.getOutputStream(), productos);
		} catch (ServiceException e) {
			response.sendError(HttpServletResponse.SC_NOT_FOUND, "Error al recuperar la lista de productos");
		} catch (JacksonException e) {
			response.sendError(HttpServletResponse.SC_INTERNAL_SERVER_ERROR, "Error al serializar los datos a JSON");
		}
	}

	// Usado en el doGet, cuando la petición GET lleva get tras producto/ y una query con una id (Ejemplo:
	// http://localhost:8080/Tienda-JDBC/productos/get?id=10)
	private void recuperarProducto(String stringId, HttpServletResponse response) throws IOException {
		try {
			int id = Integer.parseInt(stringId);
			Producto producto = service.getById(id);
			if (producto != null) {
				response.setStatus(HttpServletResponse.SC_OK);
				// ObjectMapper.writeValue(OutputStream out, Object value) serializa cualquier objeto en formato JSON y lo
				// manda por el OutputStream que le demos
				mapper.writeValue(response.getOutputStream(), producto);
			} else {
				response.sendError(HttpServletResponse.SC_NOT_FOUND, "Error al recuperar el producto");
			}
		} catch (NumberFormatException e) {
			response.sendError(HttpServletResponse.SC_BAD_REQUEST, "El id de la petición no es valido");
		} catch (ServiceException e) {
			response.sendError(HttpServletResponse.SC_NOT_FOUND, "Error al recuperar el producto");
		} catch (JacksonException e) {
			response.sendError(HttpServletResponse.SC_INTERNAL_SERVER_ERROR, "Error al serializar los datos a JSON");
		}
	}

	// Usado en el doGet, cuando la petición GET lleva delete tras producto/ y una query con una id (Ejemplo:
	// http://localhost:8080/Tienda-JDBC/productos/delete?id=10)
	private void eliminarProducto(String stringId, HttpServletResponse response) throws IOException {
		try {
			int id = Integer.parseInt(stringId);
			int productosEliminados = service.deleteProducto(id);
			if (productosEliminados > 0) {
				response.setStatus(HttpServletResponse.SC_OK);
				mapper.writeValue(response.getOutputStream(), "Se eliminó el producto correctamente");
			} else {
				response.sendError(HttpServletResponse.SC_NOT_FOUND, "No se eliminó ningún producto");
			}
		} catch (NumberFormatException e) {
			response.sendError(HttpServletResponse.SC_BAD_REQUEST, "El id de la petición no es valido");
		} catch (ServiceException e) {
			response.sendError(HttpServletResponse.SC_NOT_FOUND, "Error al eliminar el producto");
		} catch (JacksonException e) {
			response.sendError(HttpServletResponse.SC_INTERNAL_SERVER_ERROR, "Error al serializar los datos a JSON");
		}
	}
}
