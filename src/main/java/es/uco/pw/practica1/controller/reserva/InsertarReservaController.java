package es.uco.pw.practica1.controller.reserva;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.servlet.ModelAndView;

import es.uco.pw.practica1.model.domain.reserva.Reserva;
import es.uco.pw.practica1.model.repository.ReservaRepository;

@Controller
public class InsertarReservaController {

    private final ReservaRepository reservaRepository;

    public InsertarReservaController(ReservaRepository reservaRepository) {
        this.reservaRepository = reservaRepository;
    }

    /**
     * Muestra el formulario para insertar una reserva.
     */
    @GetMapping("/insertarReserva")
    public ModelAndView mostrarFormulario() {
        ModelAndView mv = new ModelAndView("insertarReservaView");
        mv.addObject("reserva", new Reserva());
        return mv;
    }

    /**
     * Procesa el formulario y añade la reserva a la base de datos.
     */
    @PostMapping("/insertarReserva")
    public ModelAndView insertarReserva(@ModelAttribute("reserva") Reserva reserva) {
        ModelAndView mv = new ModelAndView("resultadoInsertarReservaView");

        try {
            boolean exito = reservaRepository.addReserva(reserva);
            if (exito) {
                mv.addObject("mensaje", " Reserva insertada correctamente");
            } else {
                mv.addObject("mensaje", " No se ha podido insertar la reserva. Verifica los datos.");
            }
        } catch (Exception e) {
            mv.addObject("mensaje", " Error al insertar la reserva: " + e.getMessage());
        }

        return mv;
    }
}
