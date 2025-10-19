package es.uco.pw.practica1.controller.embarcacion;

import java.util.List;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.servlet.ModelAndView;
import es.uco.pw.practica1.model.domain.embarcaciones.Embarcacion;
import es.uco.pw.practica1.model.repository.EmbarcacionRepository;

@Controller
public class ObtenerEmbarcacionesController {

    private final EmbarcacionRepository embarcacionRepository;

    public ObtenerEmbarcacionesController(EmbarcacionRepository embarcacionRepository) {
        this.embarcacionRepository = embarcacionRepository;
        this.embarcacionRepository.setSQLQueriesFileName("db/sql.properties");
    }

    @GetMapping("/verEmbarcaciones")
    public ModelAndView obtenerEmbarcaciones() {
        List<Embarcacion> embarcaciones = embarcacionRepository.obtenerEmbarcaciones();
        ModelAndView model = new ModelAndView("obtenerEmbarcacionesView");
        model.addObject("embarcaciones", embarcaciones);
        return model;
    }
}
