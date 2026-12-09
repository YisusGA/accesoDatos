package es.dam2.service;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.List;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import es.dam2.dao.ProductoDao;
import es.dam2.model.Producto;

public class ProductoService {
	private ProductoDao productoDao;
	private static final Logger logger = LogManager.getLogger(ProductoService.class);

	public ProductoService(ProductoDao productoDao) {
		this.productoDao = productoDao;
	}

	public void insertProductos(List<Producto> productos) {
		try (Connection con = DriverManager.getConnection("jdbc:mysql://localhost:3306/curso2627_tienda_jdbc", "root",
				"1234")) {
			for (Producto p : productos) {
				if (productoDao.getById(con, p.getId()) == null) {
					productoDao.insertProducto(con, p);
				}
			}
		} catch (SQLException e) {
			logger.error("Error al insertar uno o más productos", e.getMessage(), e);
		}
	}

}
