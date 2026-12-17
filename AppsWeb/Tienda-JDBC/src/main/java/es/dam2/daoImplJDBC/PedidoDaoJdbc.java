package es.dam2.daoImplJDBC;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import es.dam2.dao.PedidoDao;
import es.dam2.model.Cliente;
import es.dam2.model.LineaPedido;
import es.dam2.model.Pedido;

public class PedidoDaoJdbc implements PedidoDao {

	@Override
	public Pedido getById(Connection con, int id) throws SQLException {
		PreparedStatement ps;
		Pedido p = null;

		String consultaSql = """
				SELECT p.fecha, p.ciente_id, c.nombre
				FROM pedido p
				JOIN cliente c ON c.id = p.cliente_id
				WHERE p.id = ?
				 """;

		ps = con.prepareStatement(consultaSql);
		ps.setInt(1, id);
		ResultSet registros = ps.executeQuery();

		while (registros.next()) {
			p = new Pedido();
			p.setId(id);
			p.setFecha(registros.getDate("fecha").toLocalDate());
			Cliente cliente = new Cliente();
			cliente.setId(registros.getInt("cid"));
			cliente.setNombre(registros.getString("nombre"));
			p.setCliente(cliente);
		}
		return p;

	}

	@Override
	public Pedido getFullById(Connection con, int id) throws SQLException {
		PreparedStatement ps;
		Pedido p = null;

		String consultaSql = """
								SELECT p.id AS pedido_id,
				       p.fecha,
				       c.id AS cliente_id,
				       c.nombre AS cliente,
				       lp.id AS linea_id,
				       pr.nombre AS producto,
				       lp.cantidad,
				       lp.precio_unitario,
				       lp.cantidad * lp.precio_unitario AS subtotal
				FROM pedido p
				JOIN cliente c ON c.id = p.cliente_id
				LEFT JOIN linea_pedido lp ON lp.pedido_id = p.id
				LEFT JOIN producto pr ON pr.id = lp.producto_id
				WHERE p.id = ?;
								""";

		ps = con.prepareStatement(consultaSql);
		ps.setInt(1, id);
		ResultSet registros = ps.executeQuery();

		while (registros.next()) {
			p = new Pedido();
			p.setId(id);
			p.setFecha(registros.getDate("fecha").toLocalDate());
			Cliente cliente = new Cliente();
			cliente.setId(registros.getInt("cliente_id"));
			cliente.setNombre(registros.getString("cliente_nombre"));
			p.setCliente(cliente);
			List<LineaPedido> lp = new ArrayList<>();
			p.setLineas(lp);
		}
		// COMPLETAR ESTO POR NUESTRA CUENTA
		LineaPedido linea = new LineaPedido();
		// settear los campos de la Select
		p.getLineas().add(linea);
		
		return p;
	}

	@Override
	public void insertPedido(Connection con, Pedido pedido) {
		// TODO Auto-generated method stub

	}

}
