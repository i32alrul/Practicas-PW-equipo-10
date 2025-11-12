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

        // Cambiar tipo a familiar si era individual
        if (inscripcion.getTipo() == TipoInscripcion.INDIVIDUAL) {
            inscripcion.setTipo(TipoInscripcion.FAMILIAR);
        }

        // --- ✅ Validar DNI antes de continuar ---
        if (!esDniValido(nuevoFamiliar.getDni())) {
            model.addObject("inscripcion", inscripcion);
            model.addObject("nuevoFamiliar", new Socio());
            model.addObject("numAdultos", inscripcion.getNumAdultos());
            model.addObject("numMenores", inscripcion.getNumMenores());
            model.addObject("mensaje", "❌ El DNI introducido no es válido.");
            return model;
        }

        // --- Comprobar si el socio ya existe ---
        Socio socioExistente = socioRepository.obtenerSocioPorDni(nuevoFamiliar.getDni());
        String mensajeAccion;

        if (socioExistente != null) {
            // Si ya existe, solo se vincula
            socioRepository.actualizarIdInscripcionPorDni(socioExistente.getDni(), id);
            mensajeAccion = "El socio ya existía y se ha vinculado a la inscripción familiar.";
        } else {
            // Si no existe, se añade
            nuevoFamiliar.setIdInscripcion(id);
            socioRepository.addSocio(nuevoFamiliar);
            mensajeAccion = "Familiar añadido correctamente a la inscripción.";
        }

        // --- Recalcular familiares y cuota ---
        inscripcion.setFamiliares(socioRepository.getSociosByInscripcionId(id));
        inscripcion.recalcularCuota();
        inscripcionRepository.updateInscripcion(inscripcion);

        // --- Preparar datos para la vista ---
        model.addObject("inscripcion", inscripcion);
        model.addObject("nuevoFamiliar", new Socio());
        model.addObject("numAdultos", inscripcion.getNumAdultos());
        model.addObject("numMenores", inscripcion.getNumMenores());
        model.addObject("mensaje", String.format("%s Cuota actualizada a: %.1f €",
                mensajeAccion, inscripcion.getCuota()));

        return model;
    }

    /**
     * Comprueba si un DNI español es válido (8 dígitos + letra correcta).
     */
    private boolean esDniValido(String dni) {
        if (dni == null || !dni.matches("\\d{8}[A-Z]")) {
            return false;
        }
        String letras = "TRWAGMYFPDXBNJZSQVHLCKE";
        int numero = Integer.parseInt(dni.substring(0, 8));
        char letraEsperada = letras.charAt(numero % 23);
        char letraActual = dni.charAt(8);
        return letraEsperada == letraActual;
    }


}
