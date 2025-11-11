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


@Controller
public class AsignarPatronEmbarcacionController {
    private final EmbarcacionRepository embarcacionRepository;
    private final PatronRepository patronRepository;

    /**
     * Construye el controlador con los repositorios necesarios.
     *
     * @param embarcacionRepository Repositorio para acceder a embarcaciones.
     * @param patronRepository      Repositorio para acceder a patrones.
     */
    public AsignarPatronEmbarcacionController(EmbarcacionRepository embarcacionRepository, PatronRepository patronRepository) {
        this.embarcacionRepository = embarcacionRepository;
        this.patronRepository = patronRepository;
        String sqlQueriesFileName = "db/sql.properties";
        this.embarcacionRepository.setSQLQueriesFileName(sqlQueriesFileName);
        this.patronRepository.setSQLQueriesFileName(sqlQueriesFileName);
    }

    /**
     * Muestra la vista con la lista de embarcaciones disponibles para
     * seleccionar y asignar un patrón.
     *
     * @return ModelAndView con la vista "seleccionarEmbarcacionView" y la
     *         lista de embarcaciones bajo la clave "embarcaciones".
     */
    @GetMapping("/asignarPatronEmbarcacion")
    public ModelAndView mostrarEmbarcaciones() {
        ModelAndView modelAndView = new ModelAndView("seleccionarEmbarcacionView");
        try {
            List<Embarcacion> embarcaciones = embarcacionRepository.obtenerEmbarcaciones();
            modelAndView.addObject("embarcaciones", embarcaciones);
            return modelAndView;
        } catch (Exception e) {
            modelAndView.addObject("mensaje", "Error al cargar las embarcaciones: " + e.getMessage());
            return modelAndView;
        }
    }

    /**
     * Al recibir la matrícula seleccionada, muestra la lista de patrones
     * disponibles y la embarcación seleccionada.
     *
     * @param embarcacionMatricula Matrícula de la embarcación seleccionada.
     * @return ModelAndView con la vista "asignarPatronEmbarcacionView" y los
     *         objetos necesarios: "embarcacionSeleccionada" y "patrones".
     */
    @PostMapping("/seleccionarEmbarcacion")
    public ModelAndView mostrarPatrones(@RequestParam("embarcacionMatricula") String embarcacionMatricula) {
        ModelAndView modelAndView = new ModelAndView("asignarPatronEmbarcacionView");
        try {
            // Normalizar matrícula entrante para comparar con las almacenadas (se guardan en mayúsculas)
            final String matriculaKey = embarcacionMatricula != null ? embarcacionMatricula.trim().toUpperCase() : null;
            List<Embarcacion> embarcaciones = embarcacionRepository.obtenerEmbarcaciones();
            Embarcacion embarcacionSeleccionada = embarcaciones.stream()
                .filter(e -> e.getMatricula() != null && e.getMatricula().equals(matriculaKey))
                .findFirst()
                .orElse(null);

            List<Patron> patrones = patronRepository.obtenerPatrones();

            modelAndView.addObject("embarcacionSeleccionada", embarcacionSeleccionada);
            modelAndView.addObject("patrones", patrones);
            return modelAndView;
        } catch (Exception e) {
            modelAndView.addObject("mensaje", "Error al cargar los patrones: " + e.getMessage());
            return modelAndView;
        }
    }

    /**
     * Procesa la asignación de un patrón a una embarcación.
     * Valida que ambos existan y persiste la asignación en la base de datos.
     *
     * @param embarcacionMatricula Matrícula de la embarcación a asignar.
     * @param patronDni            DNI del patrón a asignar.
     * @return ModelAndView con la vista "resultadoAsignacionView" y claves:
     *         "mensaje" y "exito" (boolean).
     */
    @PostMapping("/procesarAsignacion")
    public ModelAndView procesarAsignacion(@RequestParam("embarcacionMatricula") String embarcacionMatricula, @RequestParam("patronDni") String patronDni) {
        ModelAndView modelAndView = new ModelAndView("resultadoAsignacionView");
        try {
            // Normalizar identificadores a mayúsculas
            final String matriculaKey = embarcacionMatricula != null ? embarcacionMatricula.trim().toUpperCase() : null;
            final String patronDniKey = patronDni != null ? patronDni.trim().toUpperCase() : null;

            // Validar formato DNI entrante
            if (patronDniKey == null || !patronDniKey.matches("^[0-9]{8}[A-Z]$")) {
                modelAndView.addObject("mensaje", "DNI de patrón inválido. Debe tener 8 números seguidos de una letra.");
                modelAndView.addObject("exito", false);
                return modelAndView;
            }
            // Buscar la embarcación por matrícula
            List<Embarcacion> embarcaciones = embarcacionRepository.obtenerEmbarcaciones();
            Embarcacion embarcacion = embarcaciones.stream()
                .filter(e -> e.getMatricula() != null && e.getMatricula().equals(matriculaKey))
                .findFirst()
                .orElse(null);
            
            // Buscar el patrón por DNI
            List<Patron> patrones = patronRepository.obtenerPatrones();
            Patron patron = patrones.stream()
                .filter(p -> p.getDni() != null && p.getDni().equals(patronDniKey))
                .findFirst()
                .orElse(null);

            if (embarcacion != null && patron != null) {
                // ASIGNACIÓN EN LA BASE DE DATOS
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
                modelAndView.addObject("mensaje", "Error: No se encontró la embarcación o el patrón especificado");
                modelAndView.addObject("exito", false);
            }
            
            return modelAndView;
        } catch (Exception e) {
            modelAndView.addObject("mensaje", "Error al asignar el patrón: " + e.getMessage());
            modelAndView.addObject("exito", false);
            return modelAndView;
        }
    }
}
