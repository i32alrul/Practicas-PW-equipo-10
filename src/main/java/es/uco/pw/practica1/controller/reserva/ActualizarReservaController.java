package es.uco.pw.practica1.controller.reserva;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.ModelAndView;
import es.uco.pw.practica1.model.domain.reserva.Reserva;
import es.uco.pw.practica1.model.repository.ReservaRepository;

@Controller
public class ActualizarReservaController {

    private final ReservaRepository reservaRepository;

    public ActualizarReservaController(ReservaRepository reservaRepository) {
        this.reservaRepository = reservaRepository;
    }

    @GetMapping("/editarReserva/{id}")
    public ModelAndView mostrarFormularioEdicion(@PathVariable int id) {
        ModelAndView mv = new ModelAndView("editarReservaView");
        try {
            Reserva reserva = reservaRepository.obtenerReservas()
                .stream()
                .filter(r -> r.getId() == id)
                .findFirst()
                .orElse(null);

            mv.addObject("reserva", reserva);
        } catch (Exception e) {
            mv.addObject("mensaje", "Error al cargar la reserva: " + e.getMessage());
        }
        return mv;
    }

    @PostMapping("/editarReserva")
    public ModelAndView actualizarReserva(@ModelAttribute("reserva") Reserva reserva) {
        ModelAndView mv = new ModelAndView("resultadoActualizarReservaView");

        try {
            boolean exito = reservaRepository.actualizarReserva(reserva);
            if (exito) {
                mv.addObject("mensaje", " Reserva actualizada correctamente");
            } else {
                mv.addObject("mensaje", " No se pudo actualizar la reserva.");
            }
        } catch (Exception e) {
            mv.addObject("mensaje", " Error al actualizar: " + e.getMessage());
        }

        return mv;
    }
}
