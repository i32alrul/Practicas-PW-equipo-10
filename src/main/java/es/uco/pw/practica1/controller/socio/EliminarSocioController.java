package es.uco.pw.practica1.controller.socio;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.ModelAndView;

import es.uco.pw.practica1.model.repository.SocioRepository;

@Controller
public class EliminarSocioController {

    private final SocioRepository socioRepository;

    public EliminarSocioController(SocioRepository socioRepository) {
        this.socioRepository = socioRepository;
    }

    /**
     * Muestra el formulario para eliminar un socio.
     */
    @GetMapping("/eliminarSocio")
    public ModelAndView mostrarFormulario() {
        ModelAndView model = new ModelAndView("eliminarSocioView");
        return model;
    }

    /**
     * Procesa la solicitud para eliminar un socio según su DNI.
     */
    @PostMapping("/eliminarSocio")
    public ModelAndView eliminarSocio(@RequestParam("dni") String dni) {
        ModelAndView model = new ModelAndView("resultadoEliminarSocioView");

        // Validar que el DNI no esté vacío
        if (dni == null || dni.trim().isEmpty()) {
            model.addObject("mensaje", " Error: El DNI no puede estar vacío.");
            return model;
        }

        // Comprobar si el socio existe antes de eliminar
        var socioExistente = socioRepository.obtenerSocioPorDni(dni);

        if (socioExistente == null) {
            model.addObject("mensaje", "⚠️ No existe ningún socio con el DNI: " + dni);
            return model;
        }

        // Eliminar el socio
        boolean exito = socioRepository.eliminarSocio(dni);

        if (exito) {
            model.addObject("mensaje", " Socio con DNI " + dni + " eliminado correctamente.");
        } else {
            model.addObject("mensaje", "Error al eliminar el socio con DNI " + dni + ".");
        }

        return model;
    }
}
