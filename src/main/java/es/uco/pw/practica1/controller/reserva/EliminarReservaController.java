package es.uco.pw.practica1.controller.reserva;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.ModelAndView;
import es.uco.pw.practica1.model.repository.ReservaRepository;

@Controller
public class EliminarReservaController {

    private final ReservaRepository reservaRepository;

    public EliminarReservaController(ReservaRepository reservaRepository) {
        this.reservaRepository = reservaRepository;
    }

    @GetMapping("/eliminarReserva")
    public ModelAndView eliminarReserva(@RequestParam("id") int id) {
        ModelAndView mv = new ModelAndView("resultadoEliminarReservaView");

        try {
            boolean exito = reservaRepository.eliminarReserva(id);
            if (exito) {
                mv.addObject("mensaje", " Reserva eliminada correctamente");
            } else {
                mv.addObject("mensaje", " No se encontró la reserva con ID " + id);
            }
        } catch (Exception e) {
            mv.addObject("mensaje", " Error al eliminar la reserva: " + e.getMessage());
        }

        return mv;
    }
}
