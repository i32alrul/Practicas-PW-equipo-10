package es.uco.pw.practica1.controller.home;


import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.servlet.ModelAndView;

/**
 * Controlador principal que muestra la página de inicio con las opciones de la aplicación.
 */
@Controller
public class HomeController {

    @GetMapping({"/", "/home"})
    public ModelAndView home() {
        ModelAndView mv = new ModelAndView("home");
        mv.addObject("titulo", "Club Náutico - Panel Principal");
        return mv;
    }
}
