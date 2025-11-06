package es.uco.pw.practica1.controller.embarcacion;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.servlet.ModelAndView;

import es.uco.pw.practica1.model.domain.embarcaciones.Embarcacion;
import es.uco.pw.practica1.model.domain.embarcaciones.TipoBarco;
import es.uco.pw.practica1.model.repository.EmbarcacionRepository;

@Controller
public class InsertarEmbarcacionController {

    private final EmbarcacionRepository embarcacionRepository;

    public InsertarEmbarcacionController(EmbarcacionRepository embarcacionRepository) {
        this.embarcacionRepository = embarcacionRepository;
    }

    @GetMapping("/insertarEmbarcacion")
    public ModelAndView mostrarFormulario() {
        ModelAndView mv = new ModelAndView("insertarEmbarcacionView");
        mv.addObject("embarcacion", new Embarcacion());
        mv.addObject("tiposBarco", TipoBarco.values());
        return mv;
    }

    @PostMapping("/insertarEmbarcacion")
    public ModelAndView insertarEmbarcacion(@ModelAttribute("embarcacion") Embarcacion embarcacion) {
        ModelAndView mv = new ModelAndView("resultadoInsertarEmbarcacionView");

        try {
            boolean exito = embarcacionRepository.addEmbarcacion(embarcacion);
            if (exito) {
                mv.addObject("mensaje", "Embarcación registrada correctamente.");
                mv.addObject("embarcacion", embarcacion);
            } else {
                mv.addObject("mensaje", "No se pudo registrar la embarcación.");
            }
        } catch (Exception e) {
            mv.addObject("mensaje", "Error al registrar embarcación: " + e.getMessage());
        }

        return mv;
    }
}
