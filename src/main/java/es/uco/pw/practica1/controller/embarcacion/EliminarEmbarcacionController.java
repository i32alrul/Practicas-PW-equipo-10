package es.uco.pw.practica1.controller.embarcacion;

import java.util.List;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.ModelAndView;

import es.uco.pw.practica1.model.domain.embarcaciones.Embarcacion;
import es.uco.pw.practica1.model.repository.EmbarcacionRepository;

@Controller
public class EliminarEmbarcacionController {

    private final EmbarcacionRepository embarcacionRepository;

    public EliminarEmbarcacionController(EmbarcacionRepository embarcacionRepository) {
        this.embarcacionRepository = embarcacionRepository;
        String sqlQueriesFileName = "db/sql.properties";
        this.embarcacionRepository.setSQLQueriesFileName(sqlQueriesFileName);
    }

    // PASO 1: Mostrar lista de embarcaciones para seleccionar cual eliminar
    @GetMapping("/eliminarEmbarcacion")
    public ModelAndView mostrarEmbarcaciones() {
        ModelAndView mv = new ModelAndView("eliminarEmbarcacionView");
        try {
            List<Embarcacion> embarcaciones = embarcacionRepository.obtenerEmbarcaciones();
            mv.addObject("embarcaciones", embarcaciones);
            return mv;
        } catch (Exception e) {
            mv.addObject("mensaje", "Error al cargar las embarcaciones: " + e.getMessage());
            return mv;
        }
    }

    // PASO 2: Procesar la eliminación con validaciones
    @PostMapping("/procesarEliminacion")
    public ModelAndView procesarEliminacion(@RequestParam("matricula") String matricula) {
        ModelAndView mv = new ModelAndView("resultadoEliminacionView");
        try {
            // Buscar la embarcación
            List<Embarcacion> embarcaciones = embarcacionRepository.obtenerEmbarcaciones();
            Embarcacion embarcacion = embarcaciones.stream()
                .filter(e -> e.getMatricula().equals(matricula))
                .findFirst()
                .orElse(null);

            if (embarcacion == null) {
                mv.addObject("mensaje", "Error: No se encontró la embarcación con matrícula " + matricula);
                mv.addObject("exito", false);
                return mv;
            }

            // ✅ VALIDACIÓN 1: Verificar si está alquilada
            boolean estaAlquilada = embarcacionRepository.estaAlquilada(matricula);
            if (estaAlquilada) {
                mv.addObject("mensaje", "No se puede eliminar la embarcación '" + embarcacion.getNombre() + 
                           "' porque actualmente está alquilada. Debe finalizar el alquiler antes de eliminarla.");
                mv.addObject("exito", false);
                return mv;
            }

            // ✅ VALIDACIÓN 2: Verificar si tiene reservas
            boolean tieneReservas = embarcacionRepository.tieneReservas(matricula);
            if (tieneReservas) {
                mv.addObject("mensaje", "No se puede eliminar la embarcación '" + embarcacion.getNombre() + 
                           "' porque tiene reservas activas. Debe cancelar las reservas antes de eliminarla.");
                mv.addObject("exito", false);
                return mv;
            }

            // ✅ ELIMINACIÓN: Si no está alquilada ni tiene reservas
            boolean eliminacionExitosa = embarcacionRepository.eliminarEmbarcacion(matricula);
            
            if (eliminacionExitosa) {
                mv.addObject("mensaje", "Embarcación '" + embarcacion.getNombre() + 
                           "' (Matrícula: " + matricula + ") eliminada correctamente de la base de datos.");
                mv.addObject("exito", true);
            } else {
                mv.addObject("mensaje", "Error: No se pudo eliminar la embarcación de la base de datos.");
                mv.addObject("exito", false);
            }

            return mv;
        } catch (Exception e) {
            mv.addObject("mensaje", "Error al eliminar la embarcación: " + e.getMessage());
            mv.addObject("exito", false);
            return mv;
        }
    }

    // Método de ayuda para probar la eliminación mediante GET (sólo para pruebas rápidas desde la UI)
    @GetMapping("/eliminarEmbarcacion/{matricula}")
    public ModelAndView eliminarPorGet(@PathVariable("matricula") String matricula) {
        // Reutilizamos la lógica existente llamando al método POST local
        return procesarEliminacion(matricula);
    }
}
