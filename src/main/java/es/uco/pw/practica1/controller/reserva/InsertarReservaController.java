package es.uco.pw.practica1.controller.reserva;

import java.time.LocalDate;
import java.util.List;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.servlet.ModelAndView;

import es.uco.pw.practica1.model.domain.reserva.Reserva;
import es.uco.pw.practica1.model.domain.patron.Patron;
import es.uco.pw.practica1.model.domain.socio.Socio;
import es.uco.pw.practica1.model.repository.ReservaRepository;
import es.uco.pw.practica1.model.repository.PatronRepository;
import es.uco.pw.practica1.model.repository.SocioRepository;

@Controller
public class InsertarReservaController {

    private final ReservaRepository reservaRepository;
    private final PatronRepository patronRepository;
    private final SocioRepository socioRepository;

    public InsertarReservaController(ReservaRepository reservaRepository,
                                     PatronRepository patronRepository,
                                     SocioRepository socioRepository) {
        this.reservaRepository = reservaRepository;
        this.patronRepository = patronRepository;
        this.socioRepository = socioRepository;
    }

    /** 
     * Muestra el formulario para insertar una nueva reserva 
     */
    @GetMapping("/insertarReserva")
    public ModelAndView mostrarFormulario() {
        ModelAndView mv = new ModelAndView("insertarReservaView");
        mv.addObject("reserva", new Reserva());

        // Enviamos listas de patrones y socios
        List<Patron> patrones = patronRepository.obtenerPatrones();
        List<Socio> socios = socioRepository.obtenerSocios();

        mv.addObject("patrones", patrones);
        mv.addObject("socios", socios);

        return mv;
    }

    /**
     * Procesa el formulario de inserción
     */
    @PostMapping("/insertarReserva")
    public ModelAndView insertarReserva(@ModelAttribute("reserva") Reserva reserva) {
        ModelAndView mv = new ModelAndView("insertarReservaView");

        // Recargamos selects
        mv.addObject("patrones", patronRepository.obtenerPatrones());
        mv.addObject("socios", socioRepository.obtenerSocios());

        try {
            if (reserva.getFechaReserva().isBefore(LocalDate.now())) {
                mv.addObject("mensaje", "⚠️ La fecha de reserva no puede ser anterior a hoy.");
                return mv;
            }

            if (!patronRepository.existePatron(reserva.getPatron())) {
                mv.addObject("mensaje", "⚠️ El patrón con DNI " + reserva.getPatron() + " no existe.");
                return mv;
            }

            // 💰 Calcular el precio antes de guardar
            reserva.calcularPrecio();

            // 💾 Insertar la reserva
            boolean exito = reservaRepository.addReserva(reserva);

            if (exito) {
                mv.addObject("mensaje", "✅ Reserva insertada correctamente. Precio: " + reserva.getPrecio() + " €");
                mv.addObject("reserva", new Reserva());
            } else {
                mv.addObject("mensaje", "⚠️ No se pudo insertar la reserva (verifica los datos).");
            }

        } catch (Exception e) {
            mv.addObject("mensaje", "❌ Error al insertar la reserva: " + e.getMessage());
        }

        return mv;
    }

}
