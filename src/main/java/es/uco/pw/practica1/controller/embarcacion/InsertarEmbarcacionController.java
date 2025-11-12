package es.uco.pw.practica1.controller.embarcacion;

import java.util.regex.Pattern;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.servlet.ModelAndView;

import es.uco.pw.practica1.model.domain.embarcaciones.Embarcacion;
import es.uco.pw.practica1.model.domain.embarcaciones.TipoBarco;
import es.uco.pw.practica1.model.domain.patron.Patron;
import es.uco.pw.practica1.model.repository.EmbarcacionRepository;
import es.uco.pw.practica1.model.repository.PatronRepository;

@Controller
public class InsertarEmbarcacionController {

    private final EmbarcacionRepository embarcacionRepository;
    private final PatronRepository patronRepository;

    public InsertarEmbarcacionController(EmbarcacionRepository embarcacionRepository, PatronRepository patronRepository) {
        this.embarcacionRepository = embarcacionRepository;
        this.patronRepository = patronRepository;
    }

    // Patrón de validación para matrículas tipo 1234ABC
    private static final Pattern MATRICULA_PATTERN = Pattern.compile("^[0-9]{4}[A-Z]{3}$");

    /** 
     * Muestra el formulario de registro de embarcaciones.
     */
    @GetMapping("/insertarEmbarcacion")
    public ModelAndView mostrarFormulario() {
        ModelAndView modelAndView = new ModelAndView("insertarEmbarcacionView");
        modelAndView.addObject("embarcacion", new Embarcacion());
        modelAndView.addObject("tiposBarco", TipoBarco.values());
        return modelAndView;
    }

    /**
     * Procesa el formulario de inserción de embarcaciones.
     */
    @PostMapping("/insertarEmbarcacion")
    public ModelAndView insertarEmbarcacion(@ModelAttribute("embarcacion") Embarcacion embarcacion) {

        ModelAndView modelAndView = new ModelAndView("resultadoInsertarEmbarcacionView");

        // Normalización de campos
        if (embarcacion.getMatricula() != null)
            embarcacion.setMatricula(embarcacion.getMatricula().trim().toUpperCase());
        if (embarcacion.getNombre() != null)
            embarcacion.setNombre(embarcacion.getNombre().trim().toUpperCase());
        if (embarcacion.getPatron() != null)
            embarcacion.setPatron(embarcacion.getPatron().trim().toUpperCase());

        // Validar formato de matrícula
        String matricula = embarcacion.getMatricula();
        if (matricula == null || !MATRICULA_PATTERN.matcher(matricula).matches()) {
            ModelAndView errorView = new ModelAndView("insertarEmbarcacionView");
            errorView.addObject("mensaje", "❌ Matrícula inválida. Debe tener 4 números seguidos de 3 letras (ej: 1234ABC).");
            errorView.addObject("embarcacion", embarcacion);
            errorView.addObject("tiposBarco", TipoBarco.values());
            return errorView;
        }

        // Comprobar si ya existe una embarcación con esa matrícula
        try {
            if (embarcacionRepository.obtenerEmbarcaciones().stream()
                    .anyMatch(e -> e.getMatricula().equalsIgnoreCase(matricula))) {
                ModelAndView errorView = new ModelAndView("insertarEmbarcacionView");
                errorView.addObject("mensaje", "⚠️ Ya existe una embarcación con matrícula " + matricula + ".");
                errorView.addObject("embarcacion", embarcacion);
                errorView.addObject("tiposBarco", TipoBarco.values());
                return errorView;
            }
        } catch (Exception ignored) {
            // si hay error al consultar, se ignora para no interrumpir la inserción
        }

        // Validar existencia del patrón
        if (embarcacion.getPatron() != null && !embarcacion.getPatron().isEmpty()) {
            Patron patron = patronRepository.obtenerPatronPorDni(embarcacion.getPatron());
            if (patron == null) {
                ModelAndView errorView = new ModelAndView("insertarEmbarcacionView");
                errorView.addObject("mensaje", "❌ El patrón con DNI " + embarcacion.getPatron() + " no existe o no está registrado.");
                errorView.addObject("embarcacion", embarcacion);
                errorView.addObject("tiposBarco", TipoBarco.values());
                return errorView;
            }
        }

        // Intentar insertar la embarcación
        try {
            boolean success = embarcacionRepository.addEmbarcacion(embarcacion);
            if (success) {
                modelAndView.addObject("mensaje", "✅ Embarcación registrada correctamente.");
                modelAndView.addObject("embarcacion", embarcacion);
            } else {
                modelAndView.addObject("mensaje", "⚠️ No se pudo registrar la embarcación.");
            }
        } catch (Exception e) {
            modelAndView.addObject("mensaje", "❌ Error al registrar embarcación: " + e.getMessage());
            modelAndView.addObject("embarcacion", embarcacion);
        }

        return modelAndView;
    }
}
