package es.uco.pw.practica1.controller.socio;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.servlet.ModelAndView;

import es.uco.pw.practica1.model.domain.socio.Socio;
import es.uco.pw.practica1.model.domain.inscripcion.Inscripcion;
import es.uco.pw.practica1.model.domain.inscripcion.TipoInscripcion;
import es.uco.pw.practica1.model.repository.SocioRepository;
import es.uco.pw.practica1.model.repository.InscripcionRepository;


@Controller
public class InsertarSociosController {

    private final SocioRepository socioRepository;
    private final InscripcionRepository inscripcionRepository;

    public InsertarSociosController(SocioRepository socioRepository, InscripcionRepository inscripcionRepository) {
        this.socioRepository = socioRepository;
        this.inscripcionRepository = inscripcionRepository;
    }

    @GetMapping("/insertarSocio")
    public ModelAndView mostrarFormulario() {
        ModelAndView model = new ModelAndView("insertarSocioView");
        model.addObject("socio", new Socio());
        return model;
    }

    @PostMapping("/insertarSocio")
    public ModelAndView addSocio(@ModelAttribute("socio") Socio socio) {
        ModelAndView model = new ModelAndView("resultadoInsertarSocioView");

        //  Validar que el DNI no esté vacío
        if (socio.getDni() == null || socio.getDni().isEmpty()) {
            model.addObject("mensaje", " Error: El DNI no puede estar vacío.");
            return model;
        }

        //  Comprobar si ya existe el socio en la base de datos

        System.out.println("DNI socio que vamos a insertar: " + socio.getDni());

        Socio socioExistente = socioRepository.obtenerSocioPorDni(socio.getDni());

        if (socioExistente != null) {
            model.addObject("mensaje", " El socio con DNI " + socio.getDni() + " ya existe.");
        } else {
            int nuevoId = generarNuevoId();

            Inscripcion inscripcion = new Inscripcion();
            inscripcion.setId(nuevoId);
            inscripcion.setDni(socio.getDni());
            inscripcion.setTipo(TipoInscripcion.INDIVIDUAL);
            inscripcion.setCuota(300.0);

            boolean inscripcionCreada = inscripcionRepository.addInscripcion(inscripcion);

            if (!inscripcionCreada) {
                model.addObject("mensaje", "No se pudo crear la inscripción para el socio.");
                return model;
            }

            // 2️⃣ Asignar el ID de inscripción al socio antes de insertarlo
            socio.setIdInscripcion(nuevoId);

            // 3️⃣ Insertar el socio con el idInscripcion correcto
            boolean socioInsertado = socioRepository.addSocio(socio);

            if (socioInsertado) {
                model.addObject("mensaje", "Socio e inscripción creados correctamente (ID Inscripción: " + nuevoId + ").");
            } else {
                model.addObject("mensaje", "No se pudo insertar el socio, aunque se creó la inscripción.");
            }

        }
        return model;
    }



    private int generarNuevoId() {
        int maxId = inscripcionRepository.obtenerMaxId();
        return maxId + 1;
    }

}
