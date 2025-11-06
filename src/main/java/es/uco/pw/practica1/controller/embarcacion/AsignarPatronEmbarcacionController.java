package es.uco.pw.practica1.controller.embarcacion;


import java.util.List;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.ModelAndView;

import es.uco.pw.practica1.model.domain.embarcaciones.Embarcacion;
import es.uco.pw.practica1.model.domain.patron.Patron;
import es.uco.pw.practica1.model.repository.EmbarcacionRepository;
import es.uco.pw.practica1.model.repository.PatronRepository;


@Controller
public class AsignarPatronEmbarcacionController {

    private final EmbarcacionRepository embarcacionRepository;
    private final PatronRepository patronRepository;

    public AsignarPatronEmbarcacionController(EmbarcacionRepository embarcacionRepository, PatronRepository patronRepository) {
        this.embarcacionRepository = embarcacionRepository;
        this.patronRepository = patronRepository;
        String sqlQueriesFileName = "db/sql.properties";
        this.embarcacionRepository.setSQLQueriesFileName(sqlQueriesFileName);
        this.patronRepository.setSQLQueriesFileName(sqlQueriesFileName);
    }

    @GetMapping("/asignarPatronEmbarcacion")
    public ModelAndView mostrarEmbarcaciones() {
        ModelAndView mv = new ModelAndView("seleccionarEmbarcacionView");
        try {
            List<Embarcacion> embarcaciones = embarcacionRepository.obtenerEmbarcaciones();
            mv.addObject("embarcaciones", embarcaciones);
            return mv;
        } catch (Exception e) {
            mv.addObject("mensaje", "Error al cargar las embarcaciones: " + e.getMessage());
            return mv;
        }
    }

    @PostMapping("/seleccionarEmbarcacion")
    public ModelAndView mostrarPatrones(@RequestParam("embarcacionMatricula") String embarcacionMatricula) {
        ModelAndView mv = new ModelAndView("asignarPatronEmbarcacionView");
        try {
            
            List<Embarcacion> embarcaciones = embarcacionRepository.obtenerEmbarcaciones();
            Embarcacion embarcacionSeleccionada = embarcaciones.stream()
                .filter(e -> e.getMatricula().equals(embarcacionMatricula))
                .findFirst()
                .orElse(null);
            
            List<Patron> patrones = patronRepository.obtenerPatrones();

            mv.addObject("embarcacionSeleccionada", embarcacionSeleccionada);
            mv.addObject("patrones", patrones);
            return mv;
        } catch (Exception e) {
            mv.addObject("mensaje", "Error al cargar los patrones: " + e.getMessage());
            return mv;
        }
    }

    @PostMapping("/procesarAsignacion")
    public ModelAndView procesarAsignacion(@RequestParam("embarcacionMatricula") String embarcacionMatricula, @RequestParam("patronDni") String patronDni) {
        ModelAndView mv = new ModelAndView("resultadoAsignacionView");
        try {
            // Buscar la embarcación por matrícula
            List<Embarcacion> embarcaciones = embarcacionRepository.obtenerEmbarcaciones();
            Embarcacion embarcacion = embarcaciones.stream()
                .filter(e -> e.getMatricula().equals(embarcacionMatricula))
                .findFirst()
                .orElse(null);
            
            // Buscar el patrón por DNI
            List<Patron> patrones = patronRepository.obtenerPatrones();
            Patron patron = patrones.stream()
                .filter(p -> p.getDni().equals(patronDni))
                .findFirst()
                .orElse(null);

            if (embarcacion != null && patron != null) {
                // ASIGNACIÓN EN LA BASE DE DATOS
                boolean asignacionExitosa = embarcacionRepository.asignarPatron(embarcacionMatricula, patronDni);
                
                if (asignacionExitosa) {
                    mv.addObject("mensaje", "Patrón " + patron.getNombre() + " " + patron.getApellidos() + 
                               " (DNI: " + patronDni + ") asignado correctamente a la embarcación " + 
                               embarcacion.getNombre() + " (Matrícula: " + embarcacionMatricula + ")");
                    mv.addObject("exito", true);
                } else {
                    mv.addObject("mensaje", "Error: No se pudo realizar la asignación en la base de datos");
                    mv.addObject("exito", false);
                }
            } else {
                mv.addObject("mensaje", "Error: No se encontró la embarcación o el patrón especificado");
                mv.addObject("exito", false);
            }
            
            return mv;
        } catch (Exception e) {
            mv.addObject("mensaje", "Error al asignar el patrón: " + e.getMessage());
            mv.addObject("exito", false);
            return mv;
        }
    }
}
