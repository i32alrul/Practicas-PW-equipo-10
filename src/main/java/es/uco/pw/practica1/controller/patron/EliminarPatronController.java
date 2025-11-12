package es.uco.pw.practica1.controller.patron;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.ModelAndView;

import es.uco.pw.practica1.model.repository.PatronRepository;

/**
 * Controlador para eliminar patrones.
 */
@Controller
public class EliminarPatronController {

    private final PatronRepository patronRepository;

    public EliminarPatronController(PatronRepository patronRepository) {
        this.patronRepository = patronRepository;
        this.patronRepository.setSQLQueriesFileName("db/sql.properties");
    }

    /**
     * Elimina un patrón por su DNI y muestra el resultado.
     *
     * @param dni DNI del patrón a eliminar.
     * @return vista con el mensaje del resultado.
     */
    @PostMapping("/eliminarPatron")
    public ModelAndView eliminarPatron(@RequestParam("dni") String dni) {
        ModelAndView mv = new ModelAndView("resultadoEliminacionPatronView");
        System.out.println("DEBUG: eliminarPatron() called with dni=" + dni);
        try {
            if (dni == null || dni.trim().isEmpty()) {
                mv.addObject("mensaje", "DNI inválido.");
                return mv;
            }
            String dniKey = dni.trim().toUpperCase();
            System.out.println("DEBUG: Normalized DNI=" + dniKey);
            boolean eliminado = patronRepository.eliminarPatron(dniKey);
            System.out.println("DEBUG: eliminarPatron result=" + eliminado);
            if (eliminado) {
                mv.addObject("mensaje", "Patrón con DNI " + dniKey + " eliminado correctamente.");
            } else {
                mv.addObject("mensaje", "No se encontró ningún patrón con DNI " + dniKey + ".");
            }
            return mv;
        } catch (Exception e) {
            System.err.println("ERROR in eliminarPatron: " + e.getMessage());
            e.printStackTrace();
            mv.addObject("mensaje", "Error al eliminar patrón: " + e.getMessage());
            return mv;
        }
    }

}
