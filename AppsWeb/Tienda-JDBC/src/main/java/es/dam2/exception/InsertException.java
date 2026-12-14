package es.dam2.exception;

public class InsertException extends Exception {
	private static final long serialVersionUID = 1L;

	public InsertException() {
		super("Error de inserción del Service en la DB");
	}
	
	

}
