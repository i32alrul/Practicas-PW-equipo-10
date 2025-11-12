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

    @GetMapping("/insertarAlquiler")
    public ModelAndView mostrarFormulario() {
        ModelAndView mv = new ModelAndView("insertarAlquilerView");
        mv.addObject("alquiler", new Alquiler());
        return mv;
    }

    @PostMapping("/insertarAlquiler")
    public ModelAndView insertarAlquiler(@ModelAttribute("alquiler") Alquiler alquiler) {
        ModelAndView mv = new ModelAndView("insertarAlquilerView");
        try {
            alquiler.calcularPrecio(); // calcula el precio antes de guardar
            boolean exito = alquilerRepository.addAlquiler(alquiler);
            mv.addObject("mensaje", exito ? "✅ Alquiler insertado correctamente. Precio: " + alquiler.getPrecio() + "€"
                                          : "⚠️ No se pudo insertar el alquiler");
        } catch (Exception e) {
            mv.addObject("mensaje", "❌ Error al insertar: " + e.getMessage());
        }
        return mv;
    }
}
