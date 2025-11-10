package es.uco.pw.practica1.controller.embarcacion;

import java.util.List;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.ModelAndView;

import es.uco.pw.practica1.model.domain.embarcaciones.Embarcacion;
import es.uco.pw.practica1.model.repository.EmbarcacionRepository;

@Controller
public class BuscarEmbarcacionesController {

    /**
     * Controlador para buscar embarcaciones. Permite filtrar por tipo o
     * listar embarcaciones disponibles.
     */

    private final EmbarcacionRepository embarcacionRepository;

    public BuscarEmbarcacionesController(EmbarcacionRepository embarcacionRepository) {
        this.embarcacionRepository = embarcacionRepository;
    }

    @GetMapping("/buscarEmbarcaciones")
    public ModelAndView buscarEmbarcaciones(@RequestParam(required = false) String tipo) {
        /**
         * Muestra la vista de búsqueda de embarcaciones. Si se recibe el
         * parámetro "tipo", filtra por tipo; en caso contrario muestra las
         * embarcaciones disponibles.
         *
         * @param tipo Tipo de embarcación a filtrar (opcional).
         * @return ModelAndView con la vista "buscarEmbarcacionesView" y la
         *         lista de embarcaciones bajo la clave "embarcaciones".
         */
        ModelAndView modelAndView = new ModelAndView("buscarEmbarcacionesView");

        try {
            List<Embarcacion> disponibles;
            if (tipo != null && !tipo.isEmpty()) {
                disponibles = embarcacionRepository.buscarPorTipo(tipo);
            } else {
                disponibles = embarcacionRepository.buscarDisponibles();
            }

            modelAndView.addObject("embarcaciones", disponibles);
        } catch (Exception e) {
            modelAndView.addObject("mensaje", " Error al buscar embarcaciones: " + e.getMessage());
        }

        return modelAndView;
    }
}
