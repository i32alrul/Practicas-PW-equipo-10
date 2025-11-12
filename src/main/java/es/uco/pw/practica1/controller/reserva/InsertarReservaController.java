package es.uco.pw.practica1.controller.reserva;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.servlet.ModelAndView;

import es.uco.pw.practica1.model.domain.reserva.Reserva;
import es.uco.pw.practica1.model.repository.ReservaRepository;
import es.uco.pw.practica1.model.repository.PatronRepository;

@Controller
public class InsertarReservaController {

    private final ReservaRepository reservaRepository;
    private final PatronRepository patronRepository; // para comprobar patrón

    public InsertarReservaController(ReservaRepository reservaRepository,
                                     PatronRepository patronRepository) {
        this.reservaRepository = reservaRepository;
        this.patronRepository = patronRepository;
    }

    @GetMapping("/insertarReserva")
    public ModelAndView mostrarFormulario() {
        ModelAndView mv = new ModelAndView("insertarReservaView");
        mv.addObject("reserva", new Reserva());
        return mv;
    }

    @PostMapping("/insertarReserva")
    public ModelAndView insertarReserva(@ModelAttribute("reserva") Reserva reserva) {
        ModelAndView mv = new ModelAndView("insertarReservaView");

        try {
            // Comprobar que el patrón existe
            if (!patronRepository.existePatron(reserva.getPatron())) {
                mv.addObject("mensaje", "⚠️ El patrón con DNI " + reserva.getPatron() + " no existe.");
                return mv;
            }

            boolean exito = reservaRepository.addReserva(reserva);

            if (exito) {
                mv.addObject("mensaje", "✅ Reserva insertada correctamente");
                mv.addObject("reserva", reserva);
            } else {
                mv.addObject("mensaje", "⚠️ No se pudo insertar la reserva (verifica los datos)");
            }

        } catch (Exception e) {
            mv.addObject("mensaje", "❌ Error al insertar la reserva: " + e.getMessage());
        }

        return mv;
    }
}
