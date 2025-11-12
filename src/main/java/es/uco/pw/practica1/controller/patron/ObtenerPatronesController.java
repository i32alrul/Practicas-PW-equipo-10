package es.uco.pw.practica1.controller.patron;

import java.util.Collections;
import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.servlet.ModelAndView;

import es.uco.pw.practica1.model.domain.patron.Patron;
import es.uco.pw.practica1.model.repository.PatronRepository;

/**
 * Controlador para obtener y mostrar todos los patrones.
 */
@Controller
public class ObtenerPatronesController {
    private final PatronRepository patronRepository;
    private static final Logger logger = LoggerFactory.getLogger(ObtenerPatronesController.class);

    /**
     * Construye el controlador con el repositorio de patrones.
     *
     * @param patronRepository Repositorio para acceder a patrones en la base de datos.
     */
    public ObtenerPatronesController(PatronRepository patronRepository) {
        this.patronRepository = patronRepository;
        String sqlQueriesFileName = "db/sql.properties";
        this.patronRepository.setSQLQueriesFileName(sqlQueriesFileName);
    }

    /**
     * Obtiene y devuelve la lista completa de patrones.
     *
     * @return ModelAndView con la vista "obtenerPatronesView" y la
     *         lista de patrones bajo la clave "patrones".
     */
    @GetMapping("/verPatrones")
    public ModelAndView obtenerPatrones() {
        List<Patron> patrones = patronRepository.obtenerPatrones();
        if (patrones == null) {
            patrones = Collections.emptyList();
        }
        logger.info("ObtenerPatronesController: returning {} patrones", patrones.size());
        ModelAndView modelAndView = new ModelAndView("obtenerPatronesView");
        modelAndView.addObject("patrones", patrones);
        return modelAndView;
    }

    /**
     * Manejo de errores para la vista de patrones.
     * En caso de error, redirige al home.
     */

}
