package es.ies.ad.servicio;

import java.io.IOException;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import jakarta.xml.bind.JAXBException;
import es.ies.ad.io.Lecturas;
import es.ies.ad.io.GuardadoJson;
import es.ies.ad.modelo.*;

public class IncidenciasService {

	/**
	 * Lee las incidencias del fichero JSON y devuelve una lista nueva con las que
	 * pertenecen al equipo indicado y tienen estado PENDIENTE.
	 */
	public List<Incidencia> pendientesEquipo(Path ficheroIncidencias, String equipoId) throws IOException {

		List<Incidencia> datos = Lecturas.leerIncidencias(ficheroIncidencias);
		List<Incidencia> resultado = new ArrayList<>();
		for (Incidencia i : datos) {
			if (equipoId.equals(i.getEquipoId()) && "PENDIENTE".equals(i.getEstado())) {
				resultado.add(i);
			}
		}
		return resultado;
	}

	// Lo hice así en el examen y es poco eficiente, pues lee varias veces en el
	// json en
	// el bucle para encontrar incidenciasPendientesEquiposActivos
//    public List<Incidencia> seleccionarPrioritarias(Path ficheroIncidencias,
//            Path ficheroEquipos, int minima) throws IOException, JAXBException {
//    	List<Incidencia> incidencias = Lecturas.leerIncidencias(ficheroIncidencias);
//    	//PUNTO 2: IMPLEMENTAR MÉTODO
//    	List<Equipo> equipos = Lecturas.leerEquipos(ficheroEquipos).getEquipos();
//    	List<Equipo> equiposActivos = equipos.stream().filter(x -> x.isActivo()).toList();
//    	List<Incidencia> incidenciasPendientesEquiposActivos = new ArrayList<>();
//    	for (Equipo equipo : equiposActivos) {
//    		incidenciasPendientesEquiposActivos.addAll(pendientesEquipo(ficheroIncidencias, equipo.getId()));
//    	}
//    	List<Incidencia> incidenciasPendientesPrioritariasEquiposActivos = new ArrayList<>();
//    	for (Incidencia incidencia : incidenciasPendientesEquiposActivos) {
//    		if (incidencia.getPrioridad() >= minima) {
//    			incidenciasPendientesPrioritariasEquiposActivos.add(incidencia);
//    		}
//    	}
//        return incidenciasPendientesPrioritariasEquiposActivos;
//    }

	// Esta es una forma mucho más eficiente de hacerlo. Uso 2 lambdas, y
	// técnicamente se podría hacer todo en una sustituyendo el equiposActivos de la
	// segunda por la lambda que rellena equiposActivos, pero sería MUY ilegible
	/**
	 * Lee las incidencias del JSON y los equipos del XML. Devuelve las incidencias
	 * PENDIENTES con prioridad mayor o igual que el parámetro "minima" cuyo equipo
	 * exista y este activo.
	 */
	public List<Incidencia> seleccionarPrioritarias(Path ficheroIncidencias, Path ficheroEquipos, int minima)
			throws IOException, JAXBException {
		// PUNTO 2: IMPLEMENTAR MÉTODO
		List<Equipo> equiposActivos = Lecturas.leerEquipos(ficheroEquipos).getEquipos().stream()
				.filter(x -> x.isActivo()).toList();
		// Para hacer esto, he tenido que generar un equals en Equipo que use el id, y
		// un Constructor por id también
		List<Incidencia> incidenciasPendientesPrioritariasEquiposActivos = Lecturas.leerIncidencias(ficheroIncidencias)
				.stream().filter(x -> x.getEstado().equalsIgnoreCase("PENDIENTE")
						&& equiposActivos.contains(new Equipo(x.getEquipoId())) && x.getPrioridad() >= minima)
				.toList();
		return incidenciasPendientesPrioritariasEquiposActivos;
	}

	/**
	 * Lee el fichero JSON y cuenta las incidencias PENDIENTES del equipo indicado,
	 * independientemente de si el equipo esta activo o no.
	 */
	public int contarPendientes(Path ficheroIncidencias, String equipoId) throws IOException {

		List<Incidencia> datos = Lecturas.leerIncidencias(ficheroIncidencias);
		int contador = 0;
		for (Incidencia i : datos) {
			if (equipoId.equals(i.getEquipoId()) && "PENDIENTE".equals(i.getEstado())) {
				contador++;
			}
		}
		return contador;
	}

	/**
	 * Lee las incidencias del JSON y los equipos del XML. Intenta asignar la
	 * incidencia indicada al tecnico de la lista recibida. Solo puede hacerlo si la
	 * incidencia existe y esta PENDIENTE, su equipo existe y esta activo, el
	 * tecnico existe, su especialidad coincide con el tipo de equipo y su carga es
	 * inferior a maximo. Si es posible, cambia el estado a ASIGNADA, guarda el
	 * identificador del tecnico, incrementa su carga y guarda las incidencias en el
	 * JSON. Devuelve true. En otro caso, devuelve false sin modificar datos. La
	 * carga del tecnico solo cambia en memoria: no hay fichero de tecnicos.
	 */
	public boolean asignar(Path ficheroIncidencias, Path ficheroEquipos, List<Tecnico> tecnicos, int incidenciaId,
			String tecnicoId, int maximo) throws IOException, JAXBException {

		List<Incidencia> datos = Lecturas.leerIncidencias(ficheroIncidencias);
		List<Equipo> equipos = Lecturas.leerEquipos(ficheroEquipos).getEquipos(); // PUNTO 3.1 SUSTITUIR!!!!!!

		Incidencia encontrada = null;
		Equipo equipo = null;
		Tecnico tecnico = null;

		// La clave aquí está en que encontrada no es una variable cuyo valor es local
		// al método, sino que apunta a la misma dirección de memoria que el elemento de
		// la lista que se encuentra. Por lo tanto, si se modifica encontrada, se está
		// modificando el elemento que vive dentro de List<Incidencia> datos. Y esta
		// colección es la que se escribe al final en el JSON llamando al método new
		// GuardadoJson().guardarSeguro(ficheroIncidencias, datos)
		for (Incidencia i : datos) {
			if (i.getId() == incidenciaId) {
				encontrada = i;
			}
		}
		if (encontrada != null) {
			for (Equipo e : equipos) {
				if (e.getId().equals(encontrada.getEquipoId())) {
					equipo = e;
				}
			}
		}
		for (Tecnico t : tecnicos) {
			if (t.getId().equals(tecnicoId)) {
				tecnico = t;
			}
		}
		boolean valido = encontrada != null && equipo != null && tecnico != null;
		if (valido) {
			valido = "PENDIENTE".equals(encontrada.getEstado()) && equipo.isActivo()
					&& equipo.getTipo().equals(tecnico.getTipo()) && tecnico.getCarga() < maximo;
		}
		if (valido) {
			encontrada.setEstado("ASIGNADA");
			// PUNTO 3.2 ASIGNAR A encontrada EL TÉCNICO CORRESPONDIENTE!!!
			encontrada.setTecnicoId(tecnicoId);
			new GuardadoJson().guardarSeguro(ficheroIncidencias, datos);
			tecnico.incrementarCarga();
		}
		return valido;
	}
}
