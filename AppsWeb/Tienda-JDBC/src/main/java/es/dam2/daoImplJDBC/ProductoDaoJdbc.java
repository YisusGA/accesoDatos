package es.dam2.daoImplJDBC;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

import es.dam2.dao.ProductoDao;
import es.dam2.model.Producto;

public class ProductoDaoJdbc implements ProductoDao {

	@Override
	public void insertProducto(Connection con, Producto producto) throws SQLException {
		PreparedStatement ps;

		// Como el id de producto se autoincrementa en la DB, no lo ponemos a mano. Y al
		// insertar un nuevo producto y no meter ese campo, tenemos que especificar a
		// que campos de producto corresponden las 3 interrogaciones
		ps = con.prepareStatement("INSERT INTO producto (nombre, precio, stock) VALUES(?,?,?)");
		ps.setString(1, producto.getNombre());
		ps.setBigDecimal(2, producto.getPrecio());
		ps.setInt(3, producto.getStock());
		ps.executeUpdate();
	}

	@Override
	public Producto getById(Connection con, int id) throws SQLException {
		PreparedStatement ps;
		Producto p = null;

		// Usar Connection.prepareStatement() hace una precompilación
		ps = con.prepareStatement("SELECT * FROM producto WHERE id = ?");
		ps.setInt(1, id);
		ResultSet registros = ps.executeQuery();

		// ResultSet.next() devuelve true si hay otro resultado, o false si no
		while (registros.next()) {
			p = new Producto();
			p.setId(id);
			p.setNombre(registros.getString("nombre"));
			p.setPrecio(registros.getBigDecimal("precio"));
			p.setStock(registros.getInt("stock"));
		}
		return p;
	}

	@Override
	public List<Producto> getAll(Connection con) throws SQLException {
		List<Producto> productos = new ArrayList<>();
		Statement sentencia = con.createStatement();
		ResultSet registros = sentencia.executeQuery("SELECT * FROM producto");

		while (registros.next()) {
			Producto p = new Producto();
			p.setId(registros.getInt("id"));
			p.setNombre(registros.getString("nombre"));
			p.setPrecio(registros.getBigDecimal("precio"));
			p.setStock(registros.getInt("stock"));
			productos.add(p);
		}
		return productos;
	}

	@Override
	public int deleteProducto(Connection con, int id) throws SQLException {
		PreparedStatement ps = con.prepareStatement("DELETE FROM producto WHERE id = ?");
		ps.setInt(1, id);
		// Esto devuelve el número de filas que se han modificado (borrado en este caso) o 0 si no se ha modificado ninguna
		return ps.executeUpdate();

	}

	@Override
	public int update(Connection con, Producto producto) throws SQLException {
		PreparedStatement ps = con.prepareStatement("UPDATE producto SET nombre=?, precio=?, stock=? WHERE id=?");
		ps.setString(1, producto.getNombre());
		ps.setBigDecimal(2, producto.getPrecio());
		ps.setInt(3, producto.getStock());
		ps.setInt(4, producto.getId());
		return ps.executeUpdate();
	}

}
