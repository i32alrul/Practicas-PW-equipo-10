package es.uco.pw.practica1.controller.patron;

import java.time.LocalDate;
import java.util.regex.Pattern;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

import es.uco.pw.practica1.model.domain.patron.Patron;
import es.uco.pw.practica1.model.repository.PatronRepository;

/**
 * Controlador para insertar nuevos patrones en el sistema.
 * Proporciona un formulario para registrar patrones y procesa el envío.
 */
@Controller
public class InsertarPatronController {

    private static final Pattern DNI_PATTERN = Pattern.compile("^[0-9]{8}[A-Z]$");
    private static final int MIN_YEAR = 1940;
    private static final int MAX_YEAR = 2007;

    private PatronRepository patronRepository;

    /**
     * Construye el controlador con el repositorio de patrones.
     *
     * @param repository Repositorio para acceder a patrones en la base de datos.
     */
    public InsertarPatronController(PatronRepository repository) {
        this.patronRepository = repository;
        this.patronRepository.setSQLQueriesFileName("db/sql.properties");
    }

    /**
     * Muestra el formulario de inserción de un nuevo patrón.
     *
     * @return Nombre de la vista "insertarPatronView".
     */
    @GetMapping("/insertarPatron")
    public String mostrarFormularioInsertar() {
        return "insertarPatronView"; // nombre del HTML en /templates/
    }

    /**
     * Procesa el envío del formulario para registrar un nuevo patrón.
     * Valida y parsea las fechas, crea el objeto Patrón y lo persiste.
     *
     * @param dni                    DNI del patrón.
     * @param nombre                 Nombre del patrón.
     * @param apellidos              Apellidos del patrón.
     * @param fechaNacimiento        Fecha de nacimiento en formato ISO (yyyy-MM-dd).
     * @param expiracionTituloPatron Fecha de expiración del título de patrón en formato ISO.
     * @param model                  Modelo para pasar datos a la vista.
     * @return Nombre de la vista con el resultado.
     */
    @PostMapping("/insertarPatron")
    public String insertarPatron(
        @RequestParam("dni") String dni,
        @RequestParam("nombre") String nombre,
        @RequestParam("apellidos") String apellidos,
        @RequestParam("fechaNacimiento") String fechaNacimiento,
        @RequestParam("expiracionTituloPatron") String expiracionTituloPatron,
        Model model
    ) {
        // Normalizar entradas a mayúsculas y quitar espacios exteriores
        if (dni != null) dni = dni.trim().toUpperCase();
        if (nombre != null) nombre = nombre.trim().toUpperCase();
        if (apellidos != null) apellidos = apellidos.trim().toUpperCase();

        // Validar formato DNI: 8 números seguidos de una letra
        if (dni == null || !DNI_PATTERN.matcher(dni).matches()) {
            model.addAttribute("resultado", "DNI inválido. Debe tener 8 números seguidos de una letra (ej: 12345678A).");
            return "insertarPatronView";
        }

        // Validar apellidos: debe contener al menos dos palabras (dos apellidos)
        if (apellidos == null) {
            model.addAttribute("resultado", "Debe introducir al menos dos apellidos.");
            return "insertarPatronView";
        }
        String[] apellidosTokens = apellidos.trim().split("\\s+");
        if (apellidosTokens.length < 2) {
            model.addAttribute("resultado", "Debe introducir al menos dos apellidos separados por un espacio.");
            return "insertarPatronView";
        }

        try {
            LocalDate fechaNac = LocalDate.parse(fechaNacimiento);
            LocalDate fechaExp = LocalDate.parse(expiracionTituloPatron);

            int year = fechaNac.getYear();
            if (year < MIN_YEAR || year > MAX_YEAR) {
                model.addAttribute("resultado", "Fecha de nacimiento inválida. El año debe estar entre " + MIN_YEAR + " y " + MAX_YEAR + ".");
                return "insertarPatronView";
            }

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