package es.dam2.dao;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;

import es.dam2.model.Producto;

public interface ProductoDao {

	/**
	 * 
	 * @param con La conexión a la base de datos
	 * @param producto El Producto a insertar
	 * @throws SQLException si hay un fallo de conexión con la DB
	 */
	void insertProducto(Connection con, Producto producto) throws SQLException;

	/**
	 * 
	 * @param con La conexión a la base de datos
	 * @param id  El id del producto a buscar
	 * @return el producto encontrado con todos sus datos, o null si no se ha
	 *         encontrado un Producto con ese id
	 * @throws SQLException si hay un fallo de conexión con la DB
	 */
	Producto getById(Connection con, int id) throws SQLException;

	/**
	 * 
	 * @param con La conexión a la base de datos
	 * @return una colección List<Producto> con todos los objetos Producto
	 *         recuperados de la tabla producto de la DB
	 * @throws SQLException si hay un fallo de conexión con la DB
	 */
	List<Producto> getAll(Connection con) throws SQLException;

	/**
	 * 
	 * @param con La conexión a la base de datos
	 * @param id  el id del Producto a borrar
	 * @return el número de productos que se han borrado, o 0 si no se ha modificado
	 *         ninguno
	 * @throws SQLException si hay un fallo de conexión con la DB
	 */
	int deleteProducto(Connection con, int id) throws SQLException;

	/**
	 * 
	 * @param con La conexión a la base de datos
	 * @param producto El Producto a modificar
	 * @return el número de productos que se ha modificado, o 0 si no se ha
	 *         modificado ninguno
	 * @throws SQLException si hay un fallo de conexión con la DB
	 */
	int update(Connection con, Producto producto) throws SQLException;
}
