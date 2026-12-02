package es.dam2.dao;

import java.sql.Connection;
import java.util.List;

import es.dam2.model.Producto;

public interface ProductoDao {
	
	void insertProducto(Connection con, Producto producto);
	Producto getById(int id);
	List<Producto> getAll();
	void deleteProducto();
	void update(Producto producto);
}
