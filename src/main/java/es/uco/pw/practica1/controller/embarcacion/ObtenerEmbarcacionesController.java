package es.uco.pw.practica1.controller.embarcacion;

import java.util.List;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.servlet.ModelAndView;

import es.uco.pw.practica1.model.domain.embarcaciones.Embarcacion;
import es.uco.pw.practica1.model.repository.EmbarcacionRepository;

@Controller
public class ObtenerEmbarcacionesController {

    /**
     * Controlador para obtener y mostrar todas las embarcaciones.
     */

    private final EmbarcacionRepository embarcacionRepository;

    public ObtenerEmbarcacionesController(EmbarcacionRepository embarcacionRepository) {
        this.embarcacionRepository = embarcacionRepository;
        this.embarcacionRepository.setSQLQueriesFileName("db/sql.properties");
    }

    @GetMapping("/verEmbarcaciones")
    public ModelAndView obtenerEmbarcaciones() {
        /**
         * Recupera todas las embarcaciones y devuelve la vista correspondiente.
         *
         * @return ModelAndView con la vista "obtenerEmbarcacionesView" y la
         *         lista de embarcaciones bajo la clave "embarcaciones".
         */
        List<Embarcacion> embarcaciones = embarcacionRepository.obtenerEmbarcaciones();
        ModelAndView modelAndView = new ModelAndView("obtenerEmbarcacionesView");
        modelAndView.addObject("embarcaciones", embarcaciones);
        return modelAndView;
    }
}
