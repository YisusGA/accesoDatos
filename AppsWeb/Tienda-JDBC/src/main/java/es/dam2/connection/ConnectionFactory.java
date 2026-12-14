package es.dam2.connection;

import java.io.IOException;
import java.io.InputStream;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

import com.zaxxer.hikari.HikariConfig;
import com.zaxxer.hikari.HikariDataSource;

public class ConnectionFactory {

	private static Properties props = new Properties();
	// Hikari es la implementación más generalizada que hay para un pool de conexiones. Y es la más usada en el contexto de Spring y de ORMs
	private static HikariDataSource pool;

	// Bloque estático que se ejecuta una vez la primera vez que se ejecuta la clase
	static {

		try {
			// Como Driver.class es una dependencia de Maven, no un Driver de Tomcat, tenemos que cargarlo manualmente con este Class.forName de debajo
			Class.forName("com.mysql.cj.jdbc.Driver");
		} catch (ClassNotFoundException e) {
			throw new ExceptionInInitializerError(e);
		}

		try (InputStream in = ConnectionFactory.class.getResourceAsStream("/bd.properties")) {
			props.load(in);
		} catch (IOException e) {

			e.printStackTrace();
		}

		// Con este if de aquí, leemos desde el fichero bd.properties si está puesto que usemos pool de conexiones o no. Si está puesto, configuramos el pool
		// y lo creamos. Si no, asignamos null al pool. Y luego gestionamos eso en el método getConnection() que hay debajo
		if (Boolean.parseBoolean(props.getProperty("pool"))) {
			// Configuramos las propiedades del pool de conexiones
			HikariConfig cfg = new HikariConfig();
			cfg.setJdbcUrl(props.getProperty("url"));
			cfg.setUsername(props.getProperty("usuario"));
			cfg.setPassword(props.getProperty("password"));
			cfg.setMaximumPoolSize(5);
			// Creamos el pool de conexiones con las propiedades leídas desde el fichero
			pool = new HikariDataSource(cfg);
		} else
			pool = null;
	}

	public static Connection getConnection() throws SQLException {

		// Al estar trabajando en una App Web, Tomcat ya lanza al principio un DriverManager para encontrar los drivers que necesita. Pero el Driver para la
		// conexión con la DB no pertenece a los Drivers de Tomcat (y no debe pertenecer a ellos, pues Tomcat no tiene nada que ver con conexiones DB). Por
		// ello, Tomcat no va a encontrar ese Driver de conexión con la DB. Y debido a esto, necesitamos cargar el driver de forma manual. Si no estuviéramos
		// haciendo una App Web, usaríamos directamente el DriverManager y este encontraría el Driver de conexión con la DB. Pero como estamos con una app
		// web y Tomcat ya llamó a DriverManager al principio, si llamamos a DriverManager tal cual, va a lanzar una excepción. Así que para evitar esto,
		// primero tenemos que registrar el Driver para la conexión de forma manual, mediante el Class.forName que hay en el bloque estático de encima.

		// Si hay pool, servimos una conexión de ese pool. Si el pool es null (porque en bd.properties hubiéramos puesto la propiedad pool como false, y por
		// lo tanto no estamos trabajando con un pool de conexiones), creamos y servimos una nueva conexión
		return pool != null ? pool.getConnection()
				: DriverManager.getConnection(props.getProperty("url"), props.getProperty("usuario"),
						props.getProperty("password"));
	}

	public static void cerrar() {
		if (pool != null)
			pool.close();
	}
}
