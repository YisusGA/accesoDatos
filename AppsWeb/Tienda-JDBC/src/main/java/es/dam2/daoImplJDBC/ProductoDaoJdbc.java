package es.dam2.daoImplJDBC;

import java.sql.Connection;
import java.sql.PreparedStatement;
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
	public Producto getById(int id) {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public List<Producto> getAll() {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public void deleteProducto() {
		// TODO Auto-generated method stub
		
	}

	@Override
	public void update(Producto producto) {
		// TODO Auto-generated method stub
		
	}

}
