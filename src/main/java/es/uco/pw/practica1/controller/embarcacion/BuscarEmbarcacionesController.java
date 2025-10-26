package es.uco.pw.practica1.controller.embarcacion;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.ModelAndView;
import es.uco.pw.practica1.model.repository.EmbarcacionRepository;
import es.uco.pw.practica1.model.domain.embarcaciones.Embarcacion;
import java.util.List;

@Controller
public class BuscarEmbarcacionesController {

    private final EmbarcacionRepository embarcacionRepository;

    public BuscarEmbarcacionesController(EmbarcacionRepository embarcacionRepository) {
        this.embarcacionRepository = embarcacionRepository;
    }

    @GetMapping("/buscarEmbarcaciones")
    public ModelAndView buscarEmbarcaciones(@RequestParam(required = false) String tipo) {
        ModelAndView mv = new ModelAndView("buscarEmbarcacionesView");

        try {
            List<Embarcacion> disponibles;
            if (tipo != null && !tipo.isEmpty()) {
                disponibles = embarcacionRepository.buscarPorTipo(tipo);
            } else {
                disponibles = embarcacionRepository.buscarDisponibles();
            }

            mv.addObject("embarcaciones", disponibles);
        } catch (Exception e) {
            mv.addObject("mensaje", " Error al buscar embarcaciones: " + e.getMessage());
        }

        return mv;
    }
}
