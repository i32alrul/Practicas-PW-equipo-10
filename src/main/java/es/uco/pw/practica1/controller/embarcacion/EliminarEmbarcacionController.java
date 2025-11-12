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

    /**
     * Controlador responsable de eliminar embarcaciones. Incluye comprobaciones
     * previas (alquileres y reservas) antes de efectuar la eliminación.
     */

    private final EmbarcacionRepository embarcacionRepository;

    public EliminarEmbarcacionController(EmbarcacionRepository embarcacionRepository) {
        this.embarcacionRepository = embarcacionRepository;
        String sqlQueriesFileName = "db/sql.properties";
        this.embarcacionRepository.setSQLQueriesFileName(sqlQueriesFileName);
    }

    // PASO 1: Mostrar lista de embarcaciones para seleccionar cual eliminar
    @GetMapping("/eliminarEmbarcacion")
    public ModelAndView mostrarEmbarcaciones() {
        /**
         * Muestra la vista con las embarcaciones para seleccionar cuál eliminar.
         *
         * @return ModelAndView con la vista "eliminarEmbarcacionView" y la
         *         lista de embarcaciones bajo la clave "embarcaciones".
         */
        ModelAndView modelAndView = new ModelAndView("eliminarEmbarcacionView");
        try {
            List<Embarcacion> embarcaciones = embarcacionRepository.obtenerEmbarcaciones();
            modelAndView.addObject("embarcaciones", embarcaciones);
            return modelAndView;
        } catch (Exception e) {
            modelAndView.addObject("mensaje", "Error al cargar las embarcaciones: " + e.getMessage());
            return modelAndView;
        }
    }

    // PASO 2: Procesar la eliminación con validaciones (POST directo desde formulario en la tabla)
    @PostMapping("/eliminarEmbarcacion")
    public ModelAndView eliminarEmbarcacionDirecto(@RequestParam("matricula") String matricula) {
        // Redirige al método procesarEliminacion para mantener la lógica centralizada
        return procesarEliminacion(matricula);
    }

    @PostMapping("/procesarEliminacion")
    public ModelAndView procesarEliminacion(@RequestParam("matricula") String matricula) {
        /**
         * Procesa la eliminación de la embarcación indicada por matrícula.
         * Realiza validaciones previas: si está alquilada o tiene reservas.
         *
         * @param matricula Matrícula de la embarcación a eliminar.
         * @return ModelAndView con la vista "resultadoEliminacionView" y
         *         claves "mensaje" y "exito".
         */
        ModelAndView modelAndView = new ModelAndView("resultadoEliminacionView");
        try {
            // Buscar la embarcación
            List<Embarcacion> embarcaciones = embarcacionRepository.obtenerEmbarcaciones();
            Embarcacion embarcacion = embarcaciones.stream()
                .filter(e -> e.getMatricula().equals(matricula))
                .findFirst()
                .orElse(null);

            if (embarcacion == null) {
                modelAndView.addObject("mensaje", "Error: No se encontró la embarcación con matrícula " + matricula);
                modelAndView.addObject("exito", false);
                return modelAndView;
            }

            // ✅ VALIDACIÓN 1: Verificar si está alquilada
            boolean estaAlquilada = embarcacionRepository.estaAlquilada(matricula);
            if (estaAlquilada) {
                modelAndView.addObject("mensaje", "No se puede eliminar la embarcación '" + embarcacion.getNombre() + 
                           "' porque actualmente está alquilada. Debe finalizar el alquiler antes de eliminarla.");
                modelAndView.addObject("exito", false);
                return modelAndView;
            }

            // ✅ VALIDACIÓN 2: Verificar si tiene reservas
            boolean tieneReservas = embarcacionRepository.tieneReservas(matricula);
            if (tieneReservas) {
                modelAndView.addObject("mensaje", "No se puede eliminar la embarcación '" + embarcacion.getNombre() + 
                           "' porque tiene reservas activas. Debe cancelar las reservas antes de eliminarla.");
                modelAndView.addObject("exito", false);
                return modelAndView;
            }

            // ✅ ELIMINACIÓN: Si no está alquilada ni tiene reservas
            boolean eliminacionExitosa = embarcacionRepository.eliminarEmbarcacion(matricula);
            
            if (eliminacionExitosa) {
                modelAndView.addObject("mensaje", "Embarcación '" + embarcacion.getNombre() + 
                           "' (Matrícula: " + matricula + ") eliminada correctamente de la base de datos.");
                modelAndView.addObject("exito", true);
            } else {
                modelAndView.addObject("mensaje", "Error: No se pudo eliminar la embarcación de la base de datos.");
                modelAndView.addObject("exito", false);
            }

            return modelAndView;
        } catch (Exception e) {
            modelAndView.addObject("mensaje", "Error al eliminar la embarcación: " + e.getMessage());
            modelAndView.addObject("exito", false);
            return modelAndView;
        }
    }

    // Método de ayuda para probar la eliminación mediante GET (sólo para pruebas rápidas desde la UI)
    @GetMapping("/eliminarEmbarcacion/{matricula}")
    public ModelAndView eliminarPorGet(@PathVariable("matricula") String matricula) {
        // Reutilizamos la lógica existente llamando al método POST local
        return procesarEliminacion(matricula);
    }
}
