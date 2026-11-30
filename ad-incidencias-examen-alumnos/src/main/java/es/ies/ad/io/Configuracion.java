package es.ies.ad.io;

import java.util.Properties;

public class Configuracion {

	public int enteroPositivo(Properties p, String clave) {

		return Integer.parseInt(p.getProperty(clave));

	}
}
