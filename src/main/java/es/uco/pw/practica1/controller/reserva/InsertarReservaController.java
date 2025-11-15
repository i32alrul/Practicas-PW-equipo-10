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

/**
 * Controlador encargado de gestionar la creación de nuevas reservas.
 *
 * <p>Permite mostrar el formulario de inserción e introducir una nueva
 * reserva en el sistema tras validar los datos proporcionados.</p>
 */
@Controller
public class InsertarReservaController {

    /** Repositorio que gestiona la persistencia de las reservas. */
    private final ReservaRepository reservaRepository;

    /** Repositorio para verificar y obtener datos de patrones. */
    private final PatronRepository patronRepository;

    /** Repositorio para obtener la información de los socios. */
    private final SocioRepository socioRepository;

    /**
     * Constructor que inicializa el controlador con los repositorios necesarios.
     *
     * @param reservaRepository Repositorio de reservas.
     * @param patronRepository Repositorio de patrones.
     * @param socioRepository Repositorio de socios.
     */
    public InsertarReservaController(ReservaRepository reservaRepository,
                                     PatronRepository patronRepository,
                                     SocioRepository socioRepository) {
        this.reservaRepository = reservaRepository;
        this.patronRepository = patronRepository;
        this.socioRepository = socioRepository;
    }

    /**
     * GET: Muestra el formulario para insertar una nueva reserva.
     *
     * <p>Además de crear un objeto vacío de reserva para el formulario,
     * también se cargan las listas de patrones y socios que serán
     * seleccionables por el usuario.</p>
     *
     * @return Vista "insertarReservaView" con los datos necesarios.
     */
    @GetMapping("/insertarReserva")
    public ModelAndView mostrarFormulario() {
        ModelAndView mv = new ModelAndView("insertarReservaView");

        // Se añade una reserva vacía para que el formulario pueda vincularse.
        mv.addObject("reserva", new Reserva());

        // Cargar patrones y socios disponibles
        List<Patron> patrones = patronRepository.obtenerPatrones();
        List<Socio> socios = socioRepository.obtenerSocios();

        mv.addObject("patrones", patrones);
        mv.addObject("socios", socios);

        return mv;
    }

    /**
     * POST: Procesa el formulario de inserción de una nueva reserva.
     *
     * <p>Valida la fecha, comprueba la existencia del patrón asociado,
     * calcula el precio final y, si todo es correcto, almacena la reserva.</p>
     *
     * @param reserva Objeto Reserva con los datos introducidos por el usuario.
     * @return Vista "insertarReservaView" con mensajes de éxito o error.
     */
    @PostMapping("/insertarReserva")
    public ModelAndView insertarReserva(@ModelAttribute("reserva") Reserva reserva) {
        ModelAndView mv = new ModelAndView("insertarReservaView");

        // Se recargan los selects para evitar que aparezcan vacíos al recargar la vista
        mv.addObject("patrones", patronRepository.obtenerPatrones());
        mv.addObject("socios", socioRepository.obtenerSocios());

        try {
            // Validación: la fecha no puede ser anterior a la actual
            if (reserva.getFechaReserva().isBefore(LocalDate.now())) {
                mv.addObject("mensaje", "⚠️ La fecha de reserva no puede ser anterior a hoy.");
                return mv;
            }

            // Validación: comprobar que el patrón existe
            if (!patronRepository.existePatron(reserva.getPatron())) {
                mv.addObject("mensaje", "⚠️ El patrón con DNI " + reserva.getPatron() + " no existe.");
                return mv;
            }

            // Calcular el precio de la reserva antes de almacenarla
            reserva.calcularPrecio();

            // Insertar la reserva en la base de datos
            boolean exito = reservaRepository.addReserva(reserva);

            if (exito) {
                mv.addObject("mensaje", "✅ Reserva insertada correctamente. Precio: " + reserva.getPrecio() + " €");
                
                // Se resetea el formulario para permitir nuevas inserciones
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
