package es.uco.pw.practica1.controller.alquiler;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.servlet.ModelAndView;

import es.uco.pw.practica1.model.domain.alquiler.Alquiler;
import es.uco.pw.practica1.model.domain.socio.Socio;
import es.uco.pw.practica1.model.repository.AlquilerRepository;
import es.uco.pw.practica1.model.repository.SocioRepository;
import es.uco.pw.practica1.model.repository.EmbarcacionRepository;

@Controller
public class InsertarAlquilerController {

    private final AlquilerRepository alquilerRepository;
    private final SocioRepository socioRepository;
    private final EmbarcacionRepository embarcacionRepository;

    public InsertarAlquilerController(AlquilerRepository alquilerRepository,
                                      SocioRepository socioRepository,
                                      EmbarcacionRepository embarcacionRepository) {
        this.alquilerRepository = alquilerRepository;
        this.socioRepository = socioRepository;
        this.embarcacionRepository = embarcacionRepository;
    }

    @GetMapping("/insertarAlquiler")
    public ModelAndView mostrarFormulario() {
        ModelAndView mv = new ModelAndView("insertarAlquilerView");
        mv.addObject("alquiler", new Alquiler());
        return mv;
    }

    @PostMapping("/insertarAlquiler")
    public ModelAndView insertarAlquiler(@ModelAttribute("alquiler") Alquiler alquiler) {
        ModelAndView mv = new ModelAndView("insertarAlquilerView");

        try {
            // === VALIDACIÓN DE SOCIO ===
            Socio socio = socioRepository.obtenerSocioPorDni(alquiler.getDniSocio());
            if (socio == null) {
                mv.addObject("mensaje", "❌ El DNI introducido no pertenece a ningún socio registrado.");
                return mv;
            }

            // ➤ EL TITULAR SE PONE AUTOMÁTICAMENTE AL NOMBRE DEL SOCIO
            alquiler.setTitular(socio.getNombre() + " " + socio.getApellidos());

            // === VALIDACIÓN DE EMBARCACIÓN ===
            if (embarcacionRepository.obtenerEmbarcaciones().stream()
                    .noneMatch(e -> e.getMatricula().equalsIgnoreCase(alquiler.getMatriculaEmbarcacion()))) {
                mv.addObject("mensaje", "❌ No existe ninguna embarcación con matrícula " + alquiler.getMatriculaEmbarcacion());
                return mv;
            }

            // === VALIDACIÓN DE FECHAS ===
            if (alquiler.getFechaInicio() == null || alquiler.getFechaFin() == null ||
                alquiler.getFechaFin().isBefore(alquiler.getFechaInicio())) {
                mv.addObject("mensaje", "❌ Las fechas no son válidas.");
                return mv;
            }

            // === COMPROBAR OCUPACIÓN DE EMBARCACIÓN ===
            boolean ocupada = alquilerRepository.obtenerAlquileres().stream().anyMatch(a ->
                a.getMatriculaEmbarcacion().equalsIgnoreCase(alquiler.getMatriculaEmbarcacion()) &&
                !(alquiler.getFechaFin().isBefore(a.getFechaInicio()) ||
                  alquiler.getFechaInicio().isAfter(a.getFechaFin()))
            );

            if (ocupada) {
                mv.addObject("mensaje", "❌ La embarcación ya está alquilada en esas fechas.");
                return mv;
            }

            // === CALCULAR PRECIO ===
            alquiler.calcularPrecio();

            // === INSERTAR ===
            boolean exito = alquilerRepository.addAlquiler(alquiler);

            mv.addObject("mensaje",
                exito ? "✅ Alquiler registrado correctamente. Titular: " + alquiler.getTitular()
                      : "⚠️ No se pudo insertar el alquiler");

        } catch (Exception e) {
            mv.addObject("mensaje", "❌ Error al insertar: " + e.getMessage());
        }

        return mv;
    }
}
