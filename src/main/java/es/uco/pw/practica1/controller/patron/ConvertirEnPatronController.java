package es.uco.pw.practica1.controller.patron;

import java.time.LocalDate;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

import es.uco.pw.practica1.model.domain.patron.Patron;
import es.uco.pw.practica1.model.domain.socio.Socio;
import es.uco.pw.practica1.model.repository.PatronRepository;
import es.uco.pw.practica1.model.repository.SocioRepository;

@Controller
public class ConvertirEnPatronController {

    private final SocioRepository socioRepository;
    private final PatronRepository patronRepository;

    public ConvertirEnPatronController(SocioRepository socioRepository, PatronRepository patronRepository) {
        this.socioRepository = socioRepository;
        this.patronRepository = patronRepository;
    }

    @GetMapping("/convertirEnPatron")
    public String mostrarFormulario(@RequestParam("dni") String dni, Model model) {

        Socio socio = socioRepository.obtenerSocioPorDni(dni);

        if (socio == null) {
            model.addAttribute("error", "El socio no existe.");
            return "convertirEnPatron";
        }

        // ⚠️ Si ya es patrón, no mostrar formulario
        if (patronRepository.existePatron(dni)) {
            model.addAttribute("error", "Este socio ya es patrón. No se puede convertir de nuevo.");
            model.addAttribute("socio", socio);
            return "convertirEnPatron";
        }

        model.addAttribute("socio", socio);
        return "convertirEnPatron";
    }

    @PostMapping("/convertirEnPatron")
    public String convertir(
            @RequestParam("dni") String dni,
            @RequestParam("expiracionTituloPatron") String expiracion,
            Model model
    ) {

        Socio socio = socioRepository.obtenerSocioPorDni(dni);

        if (socio == null) {
            model.addAttribute("error", "El socio no existe.");
            return "convertirEnPatron";
        }

        // ⚠️ Si ya es patrón, abortar
        if (patronRepository.existePatron(dni)) {
            model.addAttribute("error", "Este socio ya está registrado como patrón.");
            model.addAttribute("socio", socio);
            return "convertirEnPatron";
        }

                // ------------------------------------------------------------------
        // ⬇️ *** CORRECCIÓN IMPORTANTE ***
        // Parseamos la fecha ANTES de validar el título
        // ------------------------------------------------------------------
        LocalDate fechaExp;
        try {
            fechaExp = LocalDate.parse(expiracion);
        } catch (Exception e) {
            model.addAttribute("tipoError", "expiracionTituloPatron");
            model.addAttribute("resultado", "La fecha de expiración no tiene un formato válido.");
            return "convertirEnPatron";
        }

        // Validación del título usando esTituloValido()
        if (!esTituloValido(fechaExp)) {
            model.addAttribute("tipoError", "expiracionTituloPatron");
            model.addAttribute("resultado", "La fecha de expiración del título es inválida o ya está caducada.");
            return "convertirEnPatron";
        }
        // ------------------------------------------------------------------

        Patron patron = new Patron(
                socio.getNombre().strip(),
                socio.getApellidos().strip(),
                socio.getDni().strip(),
                socio.getFechaNacimiento(),
                fechaExp
                
        );

        try {
            patronRepository.addPatron(patron);
        } catch (Exception e) {
            model.addAttribute("error", "Error al convertir en patrón: " + e.getMessage());
            return "convertirEnPatron";
        }

        model.addAttribute("mensaje", "¡El socio ha sido convertido en patrón correctamente!");
        model.addAttribute("patron", patron);
        return "resultadoConversionPatron";
    }

    private boolean esTituloValido(LocalDate expiracionTituloPatron) {
        if (expiracionTituloPatron == null) {
            return false;
        }
        return expiracionTituloPatron.isAfter(LocalDate.now());
    }
}
