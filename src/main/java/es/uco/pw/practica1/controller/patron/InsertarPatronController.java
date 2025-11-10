package es.uco.pw.practica1.controller.patron;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import es.uco.pw.practica1.model.domain.patron.Patron;
import es.uco.pw.practica1.model.repository.PatronRepository;
//import org.springframework.beans.factory.annotation.Autowired;
import java.time.LocalDate;

@Controller
public class InsertarPatronController {

    private PatronRepository patronRepository;

public InsertarPatronController(PatronRepository repository){
this.patronRepository = repository;
this.patronRepository.setSQLQueriesFileName("db/sql.properties");
}

    // Muestra el formulario de inserción
    @GetMapping("/insertarPatron")
    public String mostrarFormularioInsertar() {
        return "insertarPatronView"; // nombre del HTML en /templates/
    }

    // Procesa el envío del formulario
    @PostMapping("/insertarPatron")
    public String insertarPatron(
        @RequestParam("dni") String dni,
        @RequestParam("nombre") String nombre,
        @RequestParam("apellidos") String apellidos,
        @RequestParam("fechaNacimiento") String fechaNacimiento,
        @RequestParam("expiracionTituloPatron") String expiracionTituloPatron,
        Model model
    ) {
        try {
            LocalDate fechaNac = LocalDate.parse(fechaNacimiento);
            LocalDate fechaExp = LocalDate.parse(expiracionTituloPatron);

            Patron patron = new Patron(
                nombre,
                apellidos, 
                dni,
                fechaNac,
                fechaExp
            );

            boolean exito = patronRepository.addPatron(patron);
            model.addAttribute("resultado", exito ? "Patrón insertado correctamente" : "Error al insertar el patrón");

        } catch (Exception e) {
            model.addAttribute("resultado", "Error: " + e.getMessage());
        }

        return "insertarPatronView";
    }
}