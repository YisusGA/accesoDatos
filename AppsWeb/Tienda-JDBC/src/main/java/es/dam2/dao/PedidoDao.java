package es.dam2.dao;

import java.sql.Connection;
import java.sql.SQLException;

import es.dam2.model.Pedido;

public interface PedidoDao {
	
	// El que usará cuando le pidamos que trabaje en modo lazy
	/**
	 * Método que recupera Pedido con el Cliente asociado
	 * @param id int que representa el id del Pedido a recuperar
	 * @return
	 */
	Pedido getById(Connection con, int id) throws SQLException;
	
	// El que usará cuando le pidamos que trabaje en modo fetch
	/**
	 * Método que recupera Pedido completo
	 * @param id int que representa el id del Pedido a recuperar
	 * @return
	 */
	Pedido getFullById(Connection con, int id) throws SQLException;

	// Este lo hacemos para ver cómo funcionan las transacciones
	
	void insertPedido(Connection con, Pedido pedido) throws SQLException;
}
