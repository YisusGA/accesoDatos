package es.dam2.service;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import es.dam2.connection.ConnectionFactory;
import es.dam2.dao.ProductoDao;
import es.dam2.daoImplJDBC.ProductoDaoJdbc;
import es.dam2.exception.ServiceException;
import es.dam2.model.Producto;

public class ProductoService {
	private ProductoDao productoDao = new ProductoDaoJdbc();
	private static final Logger logger = LogManager.getLogger(ProductoService.class);

	public ProductoService() {

	}

	// La Connection a la base de datos se tiene que llamar desde cada método de servicio, pues es el Service el que decide cuándo se ha completado una
	// transacción. El DAO realiza operaciones atómicas sobre la DB (como insertar 1 pedido), y no tendría sentido que para cada operación atómica se use
	// una conexión. Pero sí que tiene sentido que para un conjunto de operaciones que deben ejecutarse en bloque (una transacción) se abra una conexión y
	// que todas ellas se lleven a cabo bajo esa conexión, cerrándose la conexión (o devolviéndola al pool) una vez se haya completado la transacción (o
	// que haya fallado en algún punto y no se haga commit de los cambios a la DB)

	// Lo suyo es que las excepciones que se generen, se propaguen a las capas superiores. Por eso, desde el DAO propagamos las SQLException hasta el
	// Service, y en el Service también se podrán generar sus propias Exception (SQLException o las que sean). Pero lo que no tiene sentido es que el
	// Service, que es la capa que hay justo debajo de la capa de aplicación (la parte visual para el usuario) propague SQLExceptions hacia la capa de
	// aplicación. Pues hacer esto supone acoplar capas y mezclar responsabilidades. La capa de aplicación no trabaja con DB y no debería conocer las
	// SQLException. Por lo tanto, es responsabilidad del Service capturar estas excepciones relacionadas con la DB (como las SQLException), y lanzar a
	// partir de ellas excepciones personalizadas nuestras, como la InsertException de aquí debajo. Pues van a ser excepciones más sencillas, visuales e
	// informativas, que es lo que necesita la capa de aplicación, para mostrar mensajes más relevantes y con un nivel de asbtracción mayor
	public void insertProductos(List<Producto> productos) throws ServiceException {
		// Como ya vimos, al trabajar con el patrón try-with-resources, se cierra el recurso automáticamente al terminar. Al estar trabajando con un pool de
		// conexiones, la conexión no se cerrará, sino que se devolverá al pool. Esto lo hace automáticamente la clase Hikari que implementa el pool de
		// conexiones
		try (Connection con = ConnectionFactory.getConnection()) {
			for (Producto p : productos) {
				// Aquí se hacen 2 accesos a la DB para cada Producto a insertar, para getById y para insertProduct. Esto es poco eficiente, y lo ideal sería que en
				// el propio acceso para insertar considerara si ya existe ese id. Pero por ahora lo vamos a dejar así
				if (productoDao.getById(con, p.getId()) == null) {
					productoDao.insertProducto(con, p);
				}
			}
		} catch (SQLException e) {
			logger.error("Error de inserción de productos en el ProductoService");
			throw new ServiceException("Error al insertar productos en la DB desde el Service");
		}
	}
	
	public Producto getById(int id) throws ServiceException {
		try (Connection con = ConnectionFactory.getConnection()) {
			return productoDao.getById(con, id);
		} catch (SQLException e) {
			logger.error("Error de inserción de productos en el ProductoService");
			throw new ServiceException("Error al insertar productos en la DB desde el Service");
		}
	}
	
	public List<Producto> getAll() throws ServiceException {
		try (Connection con = ConnectionFactory.getConnection()) {
			return productoDao.getAll(con);
		} catch (SQLException e) {
			logger.error("Error al recuperar los productos desde el ProductoService");
			throw new ServiceException("Error al recuperar los productos desde el ProductoService");
		}
	}
	
	public int update(Producto producto) throws ServiceException {
		try (Connection con = ConnectionFactory.getConnection()) {
			return productoDao.update(con, producto);
		} catch (SQLException e) {
			logger.error("Error al actualizar el producto desde el ProductoService");
			throw new ServiceException("Error al actualizar el producto desde el ProductoService");
		}
	}
	
	public int deleteProducto(int id) throws ServiceException {
		try (Connection con = ConnectionFactory.getConnection()) {
			return productoDao.deleteProducto(con, id);
		} catch (SQLException e) {
			logger.error("Error al eliminar el producto desde el ProductoService");
			throw new ServiceException("Error al eliminar el producto desde el ProductoService");
		}
	}

}
