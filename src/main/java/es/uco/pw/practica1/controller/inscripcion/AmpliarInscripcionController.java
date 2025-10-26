package es.uco.pw.practica1.controller.inscripcion;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.servlet.ModelAndView;

import es.uco.pw.practica1.model.domain.inscripcion.Inscripcion;
import es.uco.pw.practica1.model.domain.inscripcion.TipoInscripcion;
import es.uco.pw.practica1.model.domain.socio.Socio;
import es.uco.pw.practica1.model.repository.InscripcionRepository;
import es.uco.pw.practica1.model.repository.SocioRepository;

import java.util.ArrayList;
import java.util.List;

@Controller
public class AmpliarInscripcionController {

    private final InscripcionRepository inscripcionRepository;
    private final SocioRepository socioRepository;

    public AmpliarInscripcionController(InscripcionRepository inscripcionRepository,
                                       SocioRepository socioRepository) {
        this.inscripcionRepository = inscripcionRepository;
        this.socioRepository = socioRepository;
    }

    // Mostrar formulario para ampliar inscripción
    @GetMapping("/ampliarInscripcion/{id}")
    public ModelAndView mostrarFormulario(@PathVariable("id") int id) {
        ModelAndView model = new ModelAndView("ampliarInscripcionView");
        Inscripcion inscripcion = inscripcionRepository.getInscripcionById(id);

        if (inscripcion == null) {
            model.setViewName("resultado");
            model.addObject("mensaje", "Error: Inscripción no encontrada.");
            return model;
        }

        if (inscripcion.getFamiliares() == null) {
            inscripcion.setFamiliares(new ArrayList<>());
        }

        model.addObject("inscripcion", inscripcion);
        model.addObject("nuevoFamiliar", new Socio());
        return model;
    }

    // Procesar el formulario y añadir un familiar
    @PostMapping("/ampliarInscripcion/{id}")
    public ModelAndView addFamiliar(@PathVariable("id") int id,
                                     @ModelAttribute("nuevoFamiliar") Socio nuevoFamiliar) {
        ModelAndView model = new ModelAndView("ampliarInscripcionView");
        Inscripcion inscripcion = inscripcionRepository.getInscripcionById(id);

        if (inscripcion == null) {
            model.setViewName("resultadoAmpliarInscripcionView");
            model.addObject("mensaje", "Error: Inscripción no encontrada.");
            return model;
        }

        // Cambiar tipo de inscripción a familiar si era individual
        if (inscripcion.getTipo() == TipoInscripcion.INDIVIDUAL) {
            inscripcion.setTipo(TipoInscripcion.FAMILIAR);
        }

        // Guardar el nuevo socio (familiar)
        socioRepository.addSocio(nuevoFamiliar);

        // Vincular familiar a la inscripción
        if (inscripcion.getFamiliares() == null) {
            inscripcion.setFamiliares(new ArrayList<>());
        }
        inscripcion.getFamiliares().add(nuevoFamiliar);

        // Actualizar cuota total: ejemplo simple, 1.5 veces la base por cada familiar adicional
        double cuotaBase = 100; // puedes obtenerla desde la inscripción o repositorio
        int numeroMiembros = 1 + inscripcion.getFamiliares().size(); // titular + familiares
        inscripcion.setCuota(cuotaBase * numeroMiembros);

        // Guardar cambios en la base de datos
        inscripcionRepository.updateInscripcion(inscripcion);

        // Preparar datos para la vista
        model.addObject("inscripcion", inscripcion);
        model.addObject("nuevoFamiliar", new Socio());
        model.addObject("mensaje", "Familiar añadido correctamente. Cuota actualizada a: " + inscripcion.getCuota());

        return model;
    }
}
