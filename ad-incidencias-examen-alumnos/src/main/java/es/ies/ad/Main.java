package es.ies.ad;

import java.nio.file.*;
import java.util.*;
import es.ies.ad.modelo.*;
import es.ies.ad.io.*;
import es.ies.ad.servicio.*;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class Main {
	private static final Logger LOG = LogManager.getLogger(Main.class);

	public static void main(String[] args) throws Exception {

		Path carpeta = Path.of("target/ejecucion");

		List<Equipo> equipos = Lecturas.leerEquipos(carpeta.resolve("equipos.xml")).getEquipos();

		List<Incidencia> incidencias = Lecturas.leerIncidencias(carpeta.resolve("incidencias.json"));

		Properties p = Lecturas.leerProperties(carpeta.resolve("config.properties"));

		// creamos técnicos, ya que no están en fichero:
		List<Tecnico> tecnicos = new ArrayList<>(List.of(new Tecnico("T1", "SERVIDORES", 0),
				new Tecnico("T2", "HARDWARE", 0), new Tecnico("T3", "REDES", 0)));

		int maximo = new Configuracion().enteroPositivo(p, "maximo.asignaciones");

		IncidenciasService servicio = new IncidenciasService();

		//PUNTO 1: MOSTRAR TODAS LAS INCIDENCIAS PENDIENTES DEL EQUIPO EQ01
		System.out
		.println("Incidencias pendientes EQ01: " + servicio.pendientesEquipo(carpeta.resolve("incidencias.json"), "EQ01"));

		System.out.println("Prioritarias: " + servicio.seleccionarPrioritarias(carpeta.resolve("incidencias.json"),
				carpeta.resolve("equipos.xml"), 2));

		System.out
				.println("Pendientes EQ01: " + servicio.contarPendientes(carpeta.resolve("incidencias.json"), "EQ01"));

		
		boolean asignada = servicio.asignar(carpeta.resolve("incidencias.json"), carpeta.resolve("equipos.xml"),
				tecnicos, 102, "T2", maximo);

		LOG.info("Resultado de asignacion de incidencia 102: {}", asignada);

		System.out.println("Asignacion 102: " + asignada);

		System.out.println("JSON guardado en " + carpeta.resolve("incidencias.json"));
	}
}
