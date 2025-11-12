package es.uco.pw.practica1.controller.embarcacion;

import java.util.regex.Pattern;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.servlet.ModelAndView;

import es.uco.pw.practica1.model.domain.embarcaciones.Embarcacion;
import es.uco.pw.practica1.model.domain.embarcaciones.TipoBarco;
import es.uco.pw.practica1.model.repository.EmbarcacionRepository;

@Controller
public class InsertarEmbarcacionController {

    /**
     * Controlador para insertar nuevas embarcaciones en el sistema.
     * Proporciona un formulario y procesa el envío.
     */

    private final EmbarcacionRepository embarcacionRepository;

    public InsertarEmbarcacionController(EmbarcacionRepository embarcacionRepository) {
        this.embarcacionRepository = embarcacionRepository;
    }

    private static final Pattern MATRICULA_PATTERN = Pattern.compile("^[0-9]{4}[A-Z]{3}$");

    @GetMapping("/insertarEmbarcacion")
    public ModelAndView mostrarFormulario() {
        /**
         * Muestra el formulario para registrar una nueva embarcación.
         *
         * @return ModelAndView con la vista "insertarEmbarcacionView" y los
         *         objetos necesarios: "embarcacion" y "tiposBarco".
         */
        ModelAndView modelAndView = new ModelAndView("insertarEmbarcacionView");
        modelAndView.addObject("embarcacion", new Embarcacion());
        modelAndView.addObject("tiposBarco", TipoBarco.values());
        return modelAndView;
    }

    @PostMapping("/insertarEmbarcacion")
    public ModelAndView insertarEmbarcacion(@ModelAttribute("embarcacion") Embarcacion embarcacion) {
        /**
         * Procesa el formulario de inserción y persiste la embarcación.
         *
         * @param embarcacion Objeto Embarcacion poblado desde el formulario.
         * @return ModelAndView con la vista "resultadoInsertarEmbarcacionView"
         *         y la clave "mensaje" (y "embarcacion" en caso de éxito).
         */
        ModelAndView modelAndView = new ModelAndView("resultadoInsertarEmbarcacionView");

        // Normalizar campos a mayúsculas y trim
        if (embarcacion.getMatricula() != null) {
            embarcacion.setMatricula(embarcacion.getMatricula().trim().toUpperCase());
        }
        if (embarcacion.getNombre() != null) {
            embarcacion.setNombre(embarcacion.getNombre().trim().toUpperCase());
        }
        if (embarcacion.getPatron() != null) {
            embarcacion.setPatron(embarcacion.getPatron().trim().toUpperCase());
        }

        // Validar matrícula: 4 números seguido de 3 letras
        String matricula = embarcacion.getMatricula();
        if (matricula == null || !MATRICULA_PATTERN.matcher(matricula).matches()) {
            // devolver al formulario con mensaje de error
            ModelAndView errorView = new ModelAndView("insertarEmbarcacionView");
            errorView.addObject("mensaje", "Matrícula inválida. Debe tener 4 números seguidos de 3 letras (ej: 1234ABC).");
            errorView.addObject("embarcacion", embarcacion);
            errorView.addObject("tiposBarco", TipoBarco.values());
            return errorView;
        }

        try {
            boolean success = embarcacionRepository.addEmbarcacion(embarcacion);
            if (success) {
                modelAndView.addObject("mensaje", "Embarcación registrada correctamente.");
                modelAndView.addObject("embarcacion", embarcacion);
            } else {
                modelAndView.addObject("mensaje", "No se pudo registrar la embarcación.");
            }
        } catch (Exception e) {
            modelAndView.addObject("mensaje", "Error al registrar embarcación: " + e.getMessage());
        }

        return modelAndView;
    }
}
