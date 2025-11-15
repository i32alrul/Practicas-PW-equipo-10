package es.uco.pw.practica1.controller.embarcacion;

import java.util.List;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.ModelAndView;

import es.uco.pw.practica1.model.domain.embarcaciones.Embarcacion;
import es.uco.pw.practica1.model.domain.patron.Patron;
import es.uco.pw.practica1.model.repository.EmbarcacionRepository;
import es.uco.pw.practica1.model.repository.PatronRepository;

/**
 * Controlador encargado de gestionar la asignación de un patrón a una embarcación.
 * 
 * Permite:
 * - Mostrar la lista de embarcaciones disponibles para seleccionar.
 * - Mostrar los patrones disponibles al seleccionar una embarcación.
 * - Procesar la asignación de un patrón a la embarcación, incluyendo validaciones.
 */
@Controller
public class AsignarPatronEmbarcacionController {

    // Repositorio para acceder y modificar embarcaciones
    private final EmbarcacionRepository embarcacionRepository;

    // Repositorio para acceder a los patrones disponibles
    private final PatronRepository patronRepository;

    /**
     * Constructor que inicializa los repositorios y configura el archivo SQL de consultas.
     *
     * @param embarcacionRepository Repositorio de embarcaciones.
     * @param patronRepository Repositorio de patrones.
     */
    public AsignarPatronEmbarcacionController(EmbarcacionRepository embarcacionRepository, PatronRepository patronRepository) {
        this.embarcacionRepository = embarcacionRepository;
        this.patronRepository = patronRepository;
        String sqlQueriesFileName = "db/sql.properties";
        this.embarcacionRepository.setSQLQueriesFileName(sqlQueriesFileName);
        this.patronRepository.setSQLQueriesFileName(sqlQueriesFileName);
    }

    /**
     * Muestra la vista con la lista de embarcaciones disponibles.
     *
     * @return ModelAndView con la vista "seleccionarEmbarcacionView" y la lista
     * de embarcaciones bajo la clave "embarcaciones".
     */
    @GetMapping("/asignarPatronEmbarcacion")
    public ModelAndView mostrarEmbarcaciones() {
        ModelAndView modelAndView = new ModelAndView("seleccionarEmbarcacionView");
        try {
            // Obtener todas las embarcaciones del repositorio
            List<Embarcacion> embarcaciones = embarcacionRepository.obtenerEmbarcaciones();
            // Agregar la lista de embarcaciones al modelo
            modelAndView.addObject("embarcaciones", embarcaciones);
            return modelAndView;
        } catch (Exception e) {
            // Captura de errores al obtener las embarcaciones
            modelAndView.addObject("mensaje", "Error al cargar las embarcaciones: " + e.getMessage());
            return modelAndView;
        }
    }

    /**
     * Muestra los patrones disponibles y la embarcación seleccionada al recibir la matrícula.
     *
     * @param embarcacionMatricula Matrícula de la embarcación seleccionada.
     * @return ModelAndView con la vista "asignarPatronEmbarcacionView" y los objetos
     * necesarios: "embarcacionSeleccionada" y "patrones".
     */
    @PostMapping("/seleccionarEmbarcacion")
    public ModelAndView mostrarPatrones(@RequestParam("embarcacionMatricula") String embarcacionMatricula) {
        ModelAndView modelAndView = new ModelAndView("asignarPatronEmbarcacionView");
        try {
            // Normalizar matrícula entrante a mayúsculas
            final String matriculaKey = embarcacionMatricula != null ? embarcacionMatricula.trim().toUpperCase() : null;

            // Obtener todas las embarcaciones
            List<Embarcacion> embarcaciones = embarcacionRepository.obtenerEmbarcaciones();

            // Buscar la embarcación seleccionada por matrícula
            Embarcacion embarcacionSeleccionada = embarcaciones.stream()
                    .filter(e -> e.getMatricula() != null && e.getMatricula().equals(matriculaKey))
                    .findFirst()
                    .orElse(null);

            // Obtener todos los patrones disponibles
            List<Patron> patrones = patronRepository.obtenerPatrones();

            // Agregar datos al modelo
            modelAndView.addObject("embarcacionSeleccionada", embarcacionSeleccionada);
            modelAndView.addObject("patrones", patrones);
            return modelAndView;

        } catch (Exception e) {
            // Captura de errores al cargar patrones
            modelAndView.addObject("mensaje", "Error al cargar los patrones: " + e.getMessage());
            return modelAndView;
        }
    }

    /**
     * Procesa la asignación de un patrón a una embarcación.
     *
     * @param embarcacionMatricula Matrícula de la embarcación a asignar.
     * @param patronDni DNI del patrón a asignar.
     * @return ModelAndView con la vista "resultadoAsignacionView" y claves:
     * "mensaje" y "exito" (booleano).
     */
    @PostMapping("/procesarAsignacion")
    public ModelAndView procesarAsignacion(@RequestParam("embarcacionMatricula") String embarcacionMatricula,
                                           @RequestParam("patronDni") String patronDni) {
        ModelAndView modelAndView = new ModelAndView("resultadoAsignacionView");
        try {
            // Normalizar datos a mayúsculas
            final String matriculaKey = embarcacionMatricula != null ? embarcacionMatricula.trim().toUpperCase() : null;
            final String patronDniKey = patronDni != null ? patronDni.trim().toUpperCase() : null;

            // Validar formato del DNI (8 números + 1 letra)
            if (patronDniKey == null || !patronDniKey.matches("^[0-9]{8}[A-Z]$")) {
                modelAndView.addObject("mensaje", "DNI de patrón inválido. Debe tener 8 números seguidos de una letra.");
                modelAndView.addObject("exito", false);
                return modelAndView;
            }

            // Buscar embarcación por matrícula
            List<Embarcacion> embarcaciones = embarcacionRepository.obtenerEmbarcaciones();
            Embarcacion embarcacion = embarcaciones.stream()
                    .filter(e -> e.getMatricula() != null && e.getMatricula().equals(matriculaKey))
                    .findFirst()
                    .orElse(null);

            // Buscar patrón por DNI
            List<Patron> patrones = patronRepository.obtenerPatrones();
            Patron patron = patrones.stream()
                    .filter(p -> p.getDni() != null && p.getDni().equals(patronDniKey))
                    .findFirst()
                    .orElse(null);

            if (embarcacion != null && patron != null) {
                // Intentar asignación en la base de datos
                boolean asignacionExitosa = embarcacionRepository.asignarPatron(matriculaKey, patronDniKey);

                if (asignacionExitosa) {
                    modelAndView.addObject("mensaje", "Patrón " + patron.getNombre() + " " + patron.getApellidos() +
                            " (DNI: " + patronDniKey + ") asignado correctamente a la embarcación " +
                            embarcacion.getNombre() + " (Matrícula: " + matriculaKey + ")");
                    modelAndView.addObject("exito", true);
                } else {
                    modelAndView.addObject("mensaje", "Error: No se pudo realizar la asignación en la base de datos");
                    modelAndView.addObject("exito", false);
                }
            } else {
                // Error si no se encontró la embarcación o el patrón
                modelAndView.addObject("mensaje", "Error: No se encontró la embarcación o el patrón especificado");
                modelAndView.addObject("exito", false);
            }

            return modelAndView;

        } catch (Exception e) {
            // Captura de errores generales
            modelAndView.addObject("mensaje", "Error al asignar el patrón: " + e.getMessage());
            modelAndView.addObject("exito", false);
            return modelAndView;
        }
    }
}
