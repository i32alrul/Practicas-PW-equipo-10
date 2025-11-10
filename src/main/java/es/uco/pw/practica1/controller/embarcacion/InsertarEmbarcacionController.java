package es.uco.pw.practica1.controller.embarcacion;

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
