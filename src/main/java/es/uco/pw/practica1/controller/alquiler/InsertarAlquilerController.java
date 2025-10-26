package es.uco.pw.practica1.controller.alquiler;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.servlet.ModelAndView;
import es.uco.pw.practica1.model.domain.alquiler.Alquiler;
import es.uco.pw.practica1.model.repository.AlquilerRepository;

@Controller
public class InsertarAlquilerController {

    private final AlquilerRepository alquilerRepository;

    public InsertarAlquilerController(AlquilerRepository alquilerRepository) {
        this.alquilerRepository = alquilerRepository;
    }

    //  Método para mostrar el formulario
    @GetMapping("/insertarAlquiler")
    public ModelAndView mostrarFormulario() {
        ModelAndView mv = new ModelAndView("insertarAlquilerView");
        mv.addObject("alquiler", new Alquiler());
        return mv;
    }

    //  Método para procesar el formulario
    @PostMapping("/insertarAlquiler")
    public ModelAndView insertarAlquiler(@ModelAttribute("alquiler") Alquiler alquiler) {
        ModelAndView mv = new ModelAndView("resultadoInsertarAlquilerView");

        try {
            boolean exito = alquilerRepository.addAlquiler(alquiler);
            if (exito) {
                mv.addObject("mensaje", " Alquiler insertado correctamente");
            } else {
                mv.addObject("mensaje", " No se ha podido insertar el alquiler (verifica los datos)");
            }
        } catch (Exception e) {
            mv.addObject("mensaje", " Error al insertar el alquiler: " + e.getMessage());
        }

        return mv;
    }
}
