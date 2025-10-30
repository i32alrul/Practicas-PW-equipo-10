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
    }

    @GetMapping("/insertarSocio")
    public ModelAndView mostrarFormulario() {
        ModelAndView model = new ModelAndView("insertarSocioView");
        model.addObject("socio", new Socio());
        return model;
    }

    @PostMapping("/insertarSocio")
    public ModelAndView addSocio(@ModelAttribute("socio") Socio socio) {
        ModelAndView model = new ModelAndView("resultadoInsertarSocioView");

        //  Validar que el DNI no esté vacío
        if (socio.getDni() == null || socio.getDni().isEmpty()) {
            model.addObject("mensaje", " Error: El DNI no puede estar vacío.");
            return model;
        }

        //  Comprobar si ya existe el socio en la base de datos

        System.out.println("DNI socio que vamos a insertar: " + socio.getDni());

        Socio socioExistente = socioRepository.obtenerSocioPorDni(socio.getDni());

        if (socioExistente != null) {
            model.addObject("mensaje", " El socio con DNI " + socio.getDni() + " ya existe.");
        } else {
            boolean exito = socioRepository.addSocio(socio);
            if (exito) {
                model.addObject("mensaje", " Socio insertado correctamente.");
            } else {
                model.addObject("mensaje", " No se pudo insertar el socio. Revisa los datos.");
            }
        }

        return model;
    }
}
