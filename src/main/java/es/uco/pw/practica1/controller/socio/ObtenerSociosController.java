package es.uco.pw.practica1.controller.socio;

import java.util.List;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.servlet.ModelAndView;
import es.uco.pw.practica1.model.domain.socio.Socio;
import es.uco.pw.practica1.model.repository.SocioRepository;

@Controller
public class ObtenerSociosController {

    private final SocioRepository socioRepository;

    public ObtenerSociosController(SocioRepository socioRepository) {
        this.socioRepository = socioRepository;
        this.socioRepository.setSQLQueriesFileName("db/sql.properties");
    }

    @GetMapping("/obtenerSocios")
    public ModelAndView obtenerSocios() {
        List<Socio> socios = socioRepository.obtenerSocios();
        ModelAndView model = new ModelAndView("obtenerSociosView");
        model.addObject("socios", socios);
        return model;
    }
}
