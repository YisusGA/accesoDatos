package es.dam2.daoImplJDBC;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

import es.dam2.dao.ProductoDao;
import es.dam2.model.Producto;

public class ProductoDaoJdbc implements ProductoDao {

	@Override
	public void insertProducto(Connection con, Producto producto) {
		PreparedStatement ps;
		try {
			ps = con.prepareStatement("INSERT INTO producto VALUES(?,?,?)");
			ps.setString(1, producto.getNombre());
			ps.setBigDecimal(2, producto.getPrecio());
			ps.setInt(3, producto.getStock());
			ps.executeUpdate();
		} catch (SQLException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
	}

	
	@Override
	public Producto getById(Connection con, int id) {
		PreparedStatement ps;
		Producto p = null;
		try {
			// Usar Connection.prepareStatement() hace una precompilación 
			ps = con.prepareStatement("SELECT * FROM producto WHERE id = ?");
			ps.setInt(1, id);
			ResultSet registros = ps.executeQuery();
			
			while(registros.next()) {
				p = new Producto();
				p.setId(id);
				p.setNombre(registros.getString("nombre"));
				p.setPrecio(registros.getBigDecimal("precio"));
				p.setStock(registros.getInt("stock"));
			}
		} catch (SQLException e) {
			// Si ya existe un Producto con ese id, nos va a saltar esta excepción
			e.printStackTrace();
		}
		return p;
	}

	@Override
	public List<Producto> getAll(Connection con) {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public void deleteProducto(Connection con, int id) {
		// TODO Auto-generated method stub
		
	}

	@Override
	public void update(Connection con, Producto producto) {
		// TODO Auto-generated method stub
		
	}

}
