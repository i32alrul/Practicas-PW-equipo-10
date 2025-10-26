package es.uco.pw.practica1.controller.inscripcion;

import java.util.List;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.servlet.ModelAndView;
import es.uco.pw.practica1.model.domain.inscripcion.Inscripcion;
import es.uco.pw.practica1.model.repository.InscripcionRepository;

@Controller
public class ObtenerInscripcionesController {

    private final InscripcionRepository inscripcionRepository;

    public ObtenerInscripcionesController(InscripcionRepository inscripcionRepository) {
        this.inscripcionRepository = inscripcionRepository;
        this.inscripcionRepository.setSQLQueriesFileName("db/sql.properties");
    }

    @GetMapping("/verInscripciones")
    public ModelAndView obtenerInscripciones() {
        List<Inscripcion> inscripciones = inscripcionRepository.obtenerInscripciones();
        ModelAndView model = new ModelAndView("obtenerInscripcionesView");
        model.addObject("inscripciones", inscripciones);
        return model;
    }
}


