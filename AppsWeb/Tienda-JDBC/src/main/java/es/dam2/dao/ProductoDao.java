package es.dam2.dao;

import java.sql.Connection;
import java.util.List;

import es.dam2.model.Producto;

public interface ProductoDao {
	
	void insertProducto(Connection con, Producto producto);
	/**
	 * 
	 * @param con La conexión a la base de datos
	 * @param id El id del producto a buscar
	 * @return el producto encontrado con todos sus datos, o null si no se ha encontrado un Producto con ese id
	 */
	Producto getById(Connection con, int id);
	List<Producto> getAll(Connection con);
	void deleteProducto(Connection con, int id);
	void update(Connection con, Producto producto);
}
