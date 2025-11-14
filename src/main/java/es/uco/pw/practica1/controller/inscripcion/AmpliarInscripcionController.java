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

    /* --------------------------------------------------------
       1️⃣ FORMULARIO INICIAL
    -------------------------------------------------------- */
    @GetMapping("/ampliarInscripcion")
    public ModelAndView mostrarFormularioInicial() {
        ModelAndView model = new ModelAndView("ampliarInscripcionView");
        model.addObject("inscripcion", null);
        model.addObject("nuevoFamiliar", new Socio());
        model.addObject("mensaje", "Introduce el ID de la inscripción que deseas ampliar.");
        return model;
    }

    /* --------------------------------------------------------
       2️⃣ BUSCAR INSCRIPCIÓN POR ID (POST)
    -------------------------------------------------------- */
    @PostMapping("/buscarInscripcion")
    public ModelAndView buscarInscripcionPorId(@ModelAttribute("id") int id) {
        ModelAndView model = new ModelAndView("ampliarInscripcionView");

        try {
            Inscripcion inscripcion = inscripcionRepository.getInscripcionById(id);

            if (inscripcion == null) {
                model.addObject("mensaje", "⚠ No existe ninguna inscripción con el ID " + id);
                return model;
            }

            model.addObject("inscripcion", inscripcion);
            model.addObject("nuevoFamiliar", new Socio());
            model.addObject("numAdultos", inscripcion.getNumAdultos());
            model.addObject("numMenores", inscripcion.getNumMenores());
            return model;

        } catch (Exception e) {
            model.addObject("mensaje", "⚠ Error al recuperar la inscripción. Verifique el ID ingresado.");
            return model;
        }
    }

    /* --------------------------------------------------------
       3️⃣ MOSTRAR FORMULARIO DE AMPLIACIÓN (GET /id)
    -------------------------------------------------------- */
    @GetMapping("/ampliarInscripcion/{id}")
    public ModelAndView mostrarFormulario(@PathVariable("id") int id) {
        ModelAndView model = new ModelAndView("ampliarInscripcionView");

        try {
            Inscripcion inscripcion = inscripcionRepository.getInscripcionById(id);

            if (inscripcion == null) {
                model.addObject("mensaje", "⚠ Inscripción no encontrada.");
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

        } catch (Exception e) {
            model.addObject("mensaje", "⚠ Error al recuperar la inscripción.");
            return model;
        }
    }

    /* --------------------------------------------------------
       4️⃣ AÑADIR UN FAMILIAR A LA INSCRIPCIÓN (POST /id)
    -------------------------------------------------------- */
    @PostMapping("/ampliarInscripcion/{id}")
    public ModelAndView addFamiliar(@PathVariable("id") int id,
                                    @ModelAttribute("nuevoFamiliar") Socio nuevoFamiliar) {

        ModelAndView model = new ModelAndView("ampliarInscripcionView");

        try {
            Inscripcion inscripcion = inscripcionRepository.getInscripcionById(id);

            if (inscripcion == null) {
                model.addObject("mensaje", "⚠ Inscripción no encontrada.");
                return model;
            }

            // Si era individual, pasa a familiar
            if (inscripcion.getTipo() == TipoInscripcion.INDIVIDUAL) {
                inscripcion.setTipo(TipoInscripcion.FAMILIAR);
            }

            /* VALIDACIÓN DNI */
            if (!esDniValido(nuevoFamiliar.getDni())) {
                prepararVistaError(model, inscripcion, "❌ El DNI introducido no es válido.");
                return model;
            }

            /* COMPROBAR SI EL SOCIO YA EXISTE */
            Socio socioExistente = socioRepository.obtenerSocioPorDni(nuevoFamiliar.getDni());
            String mensajeAccion;

            if (socioExistente != null) {

                // ⚠ NO PERMITIR QUE SE MUEVA A OTRA INSCRIPCIÓN
                if (socioExistente.getIdInscripcion() != id) {
                    prepararVistaError(model, inscripcion,
                            "❌ Este socio ya pertenece a otra inscripción (ID "
                                    + socioExistente.getIdInscripcion()
                                    + "). No puede añadirse a esta.");
                    return model;
                }

                mensajeAccion = "Este socio ya pertenecía a esta inscripción.";
            } else {
                /* AÑADIR NUEVO FAMILIAR */
                nuevoFamiliar.setIdInscripcion(id);
                socioRepository.addSocio(nuevoFamiliar);
                mensajeAccion = "Familiar añadido correctamente.";
            }

            /* ACTUALIZAR FAMILIARES Y CUOTA */
            inscripcion.setFamiliares(socioRepository.getSociosByInscripcionId(id));
            inscripcion.recalcularCuota();
            inscripcionRepository.updateInscripcion(inscripcion);

            /* ENVIAR A LA VISTA */
            prepararVistaCorrecta(model, inscripcion, mensajeAccion);

            return model;

        } catch (Exception e) {
            model.addObject("mensaje", "❌ Error al procesar la ampliación. Intente nuevamente.");
            return model;
        }
    }

    /* --------------------------------------------------------
       MÉTODOS AUXILIARES
    -------------------------------------------------------- */

    private void prepararVistaError(ModelAndView model, Inscripcion inscripcion, String mensaje) {
        model.addObject("inscripcion", inscripcion);
        model.addObject("nuevoFamiliar", new Socio());
        model.addObject("numAdultos", inscripcion.getNumAdultos());
        model.addObject("numMenores", inscripcion.getNumMenores());
        model.addObject("mensaje", mensaje);
    }

    private void prepararVistaCorrecta(ModelAndView model, Inscripcion inscripcion, String mensajeAccion) {
        model.addObject("inscripcion", inscripcion);
        model.addObject("nuevoFamiliar", new Socio());
        model.addObject("numAdultos", inscripcion.getNumAdultos());
        model.addObject("numMenores", inscripcion.getNumMenores());
        model.addObject("mensaje",
                mensajeAccion + String.format(" Cuota actualizada a: %.1f €", inscripcion.getCuota()));
    }

    /* --------------------------------------------------------
       5️⃣ VALIDADOR DE DNI
    -------------------------------------------------------- */
    private boolean esDniValido(String dni) {
        if (dni == null || !dni.matches("\\d{8}[A-Z]"))
            return false;

        String letras = "TRWAGMYFPDXBNJZSQVHLCKE";
        int numero = Integer.parseInt(dni.substring(0, 8));
        char letraEsperada = letras.charAt(numero % 23);
        char letraActual = dni.charAt(8);

        return letraEsperada == letraActual;
    }
}
