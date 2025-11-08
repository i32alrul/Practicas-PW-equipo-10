package es.uco.pw.practica1.controller.inscripcion;

import java.util.ArrayList;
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

@Controller
public class AmpliarInscripcionController {

    private final InscripcionRepository inscripcionRepository;
    private final SocioRepository socioRepository;

    public AmpliarInscripcionController(InscripcionRepository inscripcionRepository,
                                       SocioRepository socioRepository) {
        this.inscripcionRepository = inscripcionRepository;
        this.socioRepository = socioRepository;
    }

    //  Mostrar formulario inicial (desde el menú principal)
    @GetMapping("/ampliarInscripcion")
    public ModelAndView mostrarFormularioInicial() {
        ModelAndView model = new ModelAndView("ampliarInscripcionView");
        model.addObject("inscripcion", null);
        model.addObject("nuevoFamiliar", new Socio());
        model.addObject("mensaje", "Introduce el ID de la inscripción que deseas ampliar.");
        return model;
    }

    //  Buscar inscripción por ID (se usa desde el formulario)
    @PostMapping("/buscarInscripcion")
    public ModelAndView buscarInscripcionPorId(@ModelAttribute("id") int id) {
        ModelAndView model = new ModelAndView("ampliarInscripcionView");
        Inscripcion inscripcion = inscripcionRepository.getInscripcionById(id);

        if (inscripcion == null) {
            model.addObject("mensaje", "No se encontró ninguna inscripción con el ID: " + id);
            return model;
        }

        model.addObject("inscripcion", inscripcion);
        model.addObject("nuevoFamiliar", new Socio());
        model.addObject("numAdultos", inscripcion.getNumAdultos());
        model.addObject("numMenores", inscripcion.getNumMenores());

        return model;
    }

    // Mostrar formulario de ampliación (cuando ya se tiene el ID)
    @GetMapping("/ampliarInscripcion/{id}")
    public ModelAndView mostrarFormulario(@PathVariable("id") int id) {
        ModelAndView model = new ModelAndView("ampliarInscripcionView");
        Inscripcion inscripcion = inscripcionRepository.getInscripcionById(id);

        if (inscripcion == null) {
            model.addObject("mensaje", "Error: Inscripción no encontrada.");
            return model;
        }

        if (inscripcion.getFamiliares() == null) {
            inscripcion.setFamiliares(new ArrayList<>());
        }

        model.addObject("inscripcion", inscripcion);
        model.addObject("nuevoFamiliar", new Socio());
        model.addObject("numAdultos", inscripcion.getNumAdultos());
        model.addObject("numMenores", inscripcion.getNumMenores());

        return model;
    }

    // Procesar el formulario y añadir un familiar
   @PostMapping("/ampliarInscripcion/{id}")
public ModelAndView addFamiliar(@PathVariable("id") int id,
                                 @ModelAttribute("nuevoFamiliar") Socio nuevoFamiliar) {
    ModelAndView model = new ModelAndView("ampliarInscripcionView");
    Inscripcion inscripcion = inscripcionRepository.getInscripcionById(id);

    if (inscripcion == null) {
        model.addObject("mensaje", "Error: Inscripción no encontrada.");
        return model;
    }

    // Cambiar tipo de inscripción a familiar si era individual
    if (inscripcion.getTipo() == TipoInscripcion.INDIVIDUAL) {
        inscripcion.setTipo(TipoInscripcion.FAMILIAR);
    }

    // Asociar el familiar a la inscripción y guardarlo
    nuevoFamiliar.setIdInscripcion(id);
    socioRepository.addSocio(nuevoFamiliar);

    //  Recargar todos los familiares actuales desde la BD
    inscripcion.setFamiliares(socioRepository.getSociosByInscripcionId(id));

    //  Recalcular cuota con la lista completa
    inscripcion.recalcularCuota();

    // Guardar cambios de cuota en la BD
    inscripcionRepository.updateInscripcion(inscripcion);

    // Preparar datos para la vista
    model.addObject("inscripcion", inscripcion);
    model.addObject("nuevoFamiliar", new Socio());
    model.addObject("numAdultos", inscripcion.getNumAdultos());
    model.addObject("numMenores", inscripcion.getNumMenores());
    model.addObject("mensaje",
        String.format("Familiar añadido correctamente. Cuota actualizada a: %.1f €", inscripcion.getCuota())
    );
    return model;
}
}
