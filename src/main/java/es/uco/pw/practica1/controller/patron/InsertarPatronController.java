package es.uco.pw.practica1.controller.patron;

import java.time.LocalDate;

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

        // Pasar los datos al modelo para la vista
        model.addAttribute("dni", dni);
        model.addAttribute("nombre", nombre);
        model.addAttribute("apellidos", apellidos);
        model.addAttribute("fechaNacimiento", fechaNacimiento);
        model.addAttribute("expiracionTituloPatron", expiracionTituloPatron);

        // Validar DNI
        if (dni == null || dni.isEmpty() || !esDniValido(dni)) {
            model.addAttribute("resultado", "Error: El DNI no es válido.");
            model.addAttribute("tipoError", "dni");
            return "insertarPatronView";
        }

        // Validar apellidos
        if (apellidos == null) {
            model.addAttribute("resultado", "Debe introducir al menos dos apellidos.");
            model.addAttribute("tipoError", "otros");
            return "insertarPatronView";
        }
        String[] apellidosTokens = apellidos.trim().split("\\s+");
        if (apellidosTokens.length < 2) {
            model.addAttribute("resultado", "Debe introducir al menos dos apellidos separados por un espacio.");
            model.addAttribute("tipoError", "otros");
            return "insertarPatronView";
        }

        // ------------------------------------------------------------------
        // ⬇️ *** CORRECCIÓN IMPORTANTE ***
        // Parseamos la fecha ANTES de validar el título
        // ------------------------------------------------------------------
        LocalDate fechaExp;
        try {
            fechaExp = LocalDate.parse(expiracionTituloPatron);
        } catch (Exception e) {
            model.addAttribute("tipoError", "expiracionTituloPatron");
            model.addAttribute("resultado", "La fecha de expiración no tiene un formato válido.");
            return "insertarPatronView";
        }

        // Validación del título usando esTituloValido()
        if (!esTituloValido(fechaExp)) {
            model.addAttribute("tipoError", "expiracionTituloPatron");
            model.addAttribute("resultado", "La fecha de expiración del título es inválida o ya está caducada.");
            return "insertarPatronView";
        }
        // ------------------------------------------------------------------

        try {
            LocalDate fechaNac = LocalDate.parse(fechaNacimiento);

            // Validar edad
            if (!esEdadValida(fechaNac)) {
                model.addAttribute("resultado", "Error: El patrón debe ser mayor de 18 años y no haber nacido antes de 1940.");
                model.addAttribute("tipoError", "otros");
                return "insertarPatronView";
            }

            // Comprobar si ya existe
            try {
                if (patronRepository.existePatron(dni)) {
                    model.addAttribute("resultado", "Error: El patrón con DNI " + dni + " ya existe.");
                    model.addAttribute("tipoError", "dni");
                    return "insertarPatronView";
                }
            } catch (Exception e) {
                model.addAttribute("resultado", "Error comprobando existencia del patrón: " + e.getMessage());
                model.addAttribute("tipoError", "otros");
                return "insertarPatronView";
            }

            // Crear objeto patrón
            Patron patron = new Patron(
                nombre,
                apellidos,
                dni,
                fechaNac,
                fechaExp
            );

            boolean exito = patronRepository.addPatron(patron);
            if (exito) {
                model.addAttribute("resultado", "Patrón insertado correctamente");
                model.addAttribute("tipoExito", true);
            } else {
                model.addAttribute("resultado", "Error al insertar el patrón");
                model.addAttribute("tipoError", "otros");
            }

        } catch (Exception e) {
            model.addAttribute("resultado", "Error: " + e.getMessage());
            model.addAttribute("tipoError", "otros");
        }

        return "insertarPatronView";
    }

    /**
     * Comprueba si el DNI es válido.
     */
    private boolean esDniValido(String dni) {
        if (!dni.matches("\\d{8}[A-Z]")) {
            return false;
        }
        String letras = "TRWAGMYFPDXBNJZSQVHLCKE";
        int numero = Integer.parseInt(dni.substring(0, 8));
        char letraEsperada = letras.charAt(numero % 23);
        return dni.charAt(8) == letraEsperada;
    }

    /**
     * Comprueba si la fecha de nacimiento corresponde a una persona mayor de 18 años
     * y que no haya nacido antes de 1940.
     */
    private boolean esEdadValida(LocalDate fechaNacimiento) {
        if (fechaNacimiento == null) {
            return false;
        }
        boolean mayor18 = fechaNacimiento.plusYears(18).isBefore(LocalDate.now());
        boolean noAntes1940 = fechaNacimiento.getYear() >= 1940;
        return mayor18 && noAntes1940;
    }

    /**
     * Comprueba si la fecha de expiración del título es válida.
     * Debe ser posterior a HOY.
     */
    private boolean esTituloValido(LocalDate expiracionTituloPatron) {
        if (expiracionTituloPatron == null) {
            return false;
        }
        return expiracionTituloPatron.isAfter(LocalDate.now());
    }

}