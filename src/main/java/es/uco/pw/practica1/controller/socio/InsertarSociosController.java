package es.uco.pw.practica1.controller.socio;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.servlet.ModelAndView;
import es.uco.pw.practica1.model.domain.socio.Socio;
import es.uco.pw.practica1.model.repository.SocioRepository;

@Controller
public class InsertarSociosController {

    private final SocioRepository socioRepository;

    public InsertarSociosController(SocioRepository socioRepository) {
        this.socioRepository = socioRepository;
        this.socioRepository.setSQLQueriesFileName("db/sql.properties");
    }
    // Muestra el formulario
    @GetMapping("/insertarSocio")
    public ModelAndView mostrarFormulario() {
        ModelAndView model = new ModelAndView("insertarSocioView");
        model.addObject("socio", new Socio());
        return model;
    }

    // Procesa el formulario y guarda el socio
    @PostMapping("/insertarSocio")
    public ModelAndView addSocio(@ModelAttribute("socio") Socio socio) {
        ModelAndView model = new ModelAndView("resultadoinsertarSocioView");

        // Comprueba si el socio ya existe en la base de datos
        Socio socioExistente = socioRepository.getSocioByDni(socio.getdni());

        if (socioExistente != null) {
            // Si ya existe, no se añade y se muestra mensaje
            model.addObject("mensaje", "Error: El socio con DNI " + socio.getdni() + " ya existe.");
        } else {
            // Si no existe, se añade y se muestra mensaje de éxito
            socioRepository.addSocio(socio);
            model.addObject("mensaje", "Socio insertado correctamente.");
        }
        if (socio.getdni() == null || socio.getdni().isEmpty()) {
            model.addObject("mensaje", "Error: El DNI no puede estar vacío.");
            return model;
        }


        return model;
    }


}