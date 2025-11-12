package es.uco.pw.practica1.controller.reserva;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.servlet.ModelAndView;

import es.uco.pw.practica1.model.repository.ReservaRepository;

@Controller
public class ObtenerReservasController {

    private final ReservaRepository reservaRepository;

    public ObtenerReservasController(ReservaRepository reservaRepository) {
        this.reservaRepository = reservaRepository;
    }

    @GetMapping("/verReservas")
    public ModelAndView obtenerReservas() {
        ModelAndView mv = new ModelAndView("obtenerReservasView");

        try {
            mv.addObject("reservas", reservaRepository.obtenerReservas());
        } catch (Exception e) {
            mv.addObject("mensaje", "❌ Error al obtener las reservas: " + e.getMessage());
        }

        return mv;
    }
}
