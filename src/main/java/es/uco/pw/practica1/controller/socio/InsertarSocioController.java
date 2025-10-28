package es.uco.pw.practica1.controller.socio;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.support.SessionStatus;
import org.springframework.web.servlet.ModelAndView;

import es.uco.pw.practica1.model.domain.socio.Socio;
import es.uco.pw.practica1.model.repository.SocioRepository;

@Controller
public class InsertarSocioController {

    private final SocioRepository socioRepository;
    private final ModelAndView modelAndView = new ModelAndView();

    public InsertarSocioController(SocioRepository socioRepository) {
        this.socioRepository = socioRepository;
        // Si usas un archivo sql.properties para las consultas:
        String sqlQueriesFileName = "./src/main/resources/db/sql.properties";
        this.socioRepository.setSQLQueriesFileName(sqlQueriesFileName);
    }

    /**
     * Muestra el formulario para insertar un nuevo socio
     */
    @GetMapping("/insertarSocio")
    public ModelAndView mostrarFormulario() {
        modelAndView.setViewName("insertarSocioView.html");
        modelAndView.addObject("nuevoSocio", new Socio());
        return modelAndView;
    }

    /**
     * Procesa el formulario de inserción del socio
     */
    @PostMapping("/insertarSocio")
    public ModelAndView insertarSocio(@ModelAttribute("nuevoSocio") Socio socio, SessionStatus sessionStatus) {

        System.out.println("[InsertarSocioController] Recibido socio: " + socio.getDni() + " - " + socio.getNombre());

        // Validaciones básicas
        if (socio.getDni() == null || socio.getDni().isBlank()) {
            modelAndView.addObject("mensaje", "Error: El DNI no puede estar vacío.");
            return modelAndView;
        }

        // Comprobar si ya existe el socio
        Socio existente = socioRepository.obtenerSocioPorDni(socio.getDni());
        if (existente != null) {
            modelAndView.addObject("mensaje", "Error: El socio con DNI " + socio.getDni() + " ya existe.");
        } else {
            boolean exito = socioRepository.addSocio(socio);
            if (exito) {
                modelAndView.addObject("mensaje", "Socio insertado correctamente.");
            } else {
                modelAndView.addObject("mensaje", "No se pudo insertar el socio. Revisa los datos.");
            }
        }

        //sessionStatus.setComplete();
        this.modelAndView.setViewName("resultadoinsertarSocioView.html");
        return modelAndView;
    }
}
