package es.dam2.app;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Path;
import java.util.Properties;

import es.dam2.logica.GestionArchivo;

public class Main {

	public static void main(String[] args) {
		
		Properties properties = new Properties();
		InputStream is = Main.class.getClassLoader().getResourceAsStream("app.properties");
		try {
			properties.load(is);
			GestionArchivo gestionArchivo = new GestionArchivo(Path.of(properties.getProperty("name")));
			gestionArchivo.mostrarExpedientes();
		} catch (IOException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
	}

}
