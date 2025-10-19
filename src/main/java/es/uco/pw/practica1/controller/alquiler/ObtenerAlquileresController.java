package es.uco.pw.practica1.controller.alquiler;

import java.util.List;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.servlet.ModelAndView;
import es.uco.pw.practica1.model.domain.alquiler.Alquiler;
import es.uco.pw.practica1.model.repository.AlquilerRepository;

@Controller
public class ObtenerAlquileresController {

    private final AlquilerRepository alquilerRepository;

    public ObtenerAlquileresController(AlquilerRepository alquilerRepository) {
        this.alquilerRepository = alquilerRepository;
        this.alquilerRepository.setSQLQueriesFileName("db/sql.properties");
    }

    @GetMapping("/verAlquileres")
    public ModelAndView obtenerAlquileres() {
        List<Alquiler> alquileres = alquilerRepository.obtenerAlquileres();
        ModelAndView model = new ModelAndView("obtenerAlquileresView");
        model.addObject("alquileres", alquileres);
        return model;
    }
}
