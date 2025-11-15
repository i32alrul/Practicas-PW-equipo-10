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
 * Controlador encargado de la inserción directa de nuevos patrones en el sistema.
 *
 * <p>Proporciona tanto el formulario de registro como el procesamiento
 * de los datos enviados por el usuario, realizando validaciones completas
 * sobre el DNI, fechas relevantes y estructura del nombre. Si los datos son
 * correctos, el patrón se almacena en la base de datos a través del
 * {@link PatronRepository}.</p>
 */
@Controller
public class InsertarPatronController {

    private PatronRepository patronRepository;

    /**
     * Constructor del controlador.
     *
     * <p>Además de almacenar la referencia al repositorio, establece el archivo
     * de propiedades SQL requerido por el repositorio para la ejecución de consultas.</p>
     *
     * @param repository Repositorio encargado de la gestión y persistencia de patrones.
     */
    public InsertarPatronController(PatronRepository repository) {
        this.patronRepository = repository;
        this.patronRepository.setSQLQueriesFileName("db/sql.properties");
    }

    /**
     * GET: Muestra el formulario de inserción de un patrón.
     *
     * <p>Esta vista permite al usuario introducir los datos necesarios
     * para el registro del nuevo patrón.</p>
     *
     * @return Nombre de la vista Thymeleaf "insertarPatronView".
     */
    @GetMapping("/insertarPatron")
    public String mostrarFormularioInsertar() {
        return "insertarPatronView";
    }

    /**
     * POST: Procesa el formulario de registro de un nuevo patrón.
     *
     * <p>Realiza una serie de validaciones: estructura del DNI, formato de fechas,
     * validez del título del patrón, existencia previa del patrón en la base de datos
     * y comprobación de edad.</p>
     *
     * <p>En caso de error, se devuelven mensajes específicos indicando la causa
     * y se mantiene la vista del formulario con los datos introducidos por el usuario.</p>
     *
     * @param dni DNI del patrón.
     * @param nombre Nombre del patrón.
     * @param apellidos Apellidos (mínimo dos).
     * @param fechaNacimiento Fecha de nacimiento (ISO).
     * @param expiracionTituloPatron Fecha de caducidad del título (ISO).
     * @param model Modelo para comunicar resultados a la vista.
     * @return Vista "insertarPatronView" con el resultado del proceso.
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

        // Normalización de entradas: eliminar espacios sobrantes y pasar a mayúsculas
        if (dni != null) dni = dni.trim().toUpperCase();
        if (nombre != null) nombre = nombre.trim().toUpperCase();
        if (apellidos != null) apellidos = apellidos.trim().toUpperCase();

        // Se devuelven los datos al modelo para recargarlos en caso de error
        model.addAttribute("dni", dni);
        model.addAttribute("nombre", nombre);
        model.addAttribute("apellidos", apellidos);
        model.addAttribute("fechaNacimiento", fechaNacimiento);
        model.addAttribute("expiracionTituloPatron", expiracionTituloPatron);

        // --- Validación del DNI ---
        if (dni == null || dni.isEmpty() || !esDniValido(dni)) {
            model.addAttribute("resultado", "Error: El DNI no es válido.");
            model.addAttribute("tipoError", "dni");
            return "insertarPatronView";
        }

        // --- Validación de apellidos ---
        if (apellidos == null) {
            model.addAttribute("resultado", "Debe introducir al menos dos apellidos.");
            model.addAttribute("tipoError", "otros");
            return "insertarPatronView";
        }

        // Debe haber al menos dos apellidos separados por un espacio
        String[] apellidosTokens = apellidos.trim().split("\\s+");
        if (apellidosTokens.length < 2) {
            model.addAttribute("resultado", "Debe introducir al menos dos apellidos separados por un espacio.");
            model.addAttribute("tipoError", "otros");
            return "insertarPatronView";
        }

        // ----------------------------------------------------------------------
        // ⬇️ PARSEO DE LA FECHA DE EXPIRACIÓN DEL TÍTULO (previo a validación)
        // ----------------------------------------------------------------------
        LocalDate fechaExp;
        try {
            fechaExp = LocalDate.parse(expiracionTituloPatron);
        } catch (Exception e) {
            model.addAttribute("tipoError", "expiracionTituloPatron");
            model.addAttribute("resultado", "La fecha de expiración no tiene un formato válido.");
            return "insertarPatronView";
        }

        // Validación de la fecha del título
        if (!esTituloValido(fechaExp)) {
            model.addAttribute("tipoError", "expiracionTituloPatron");
            model.addAttribute("resultado", "La fecha de expiración del título es inválida o ya está caducada.");
            return "insertarPatronView";
        }

        try {
            // Parsear fecha de nacimiento
            LocalDate fechaNac = LocalDate.parse(fechaNacimiento);

            // Validación de edad (mayor de 18 y no nacido antes de 1940)
            if (!esEdadValida(fechaNac)) {
                model.addAttribute("resultado",
                        "Error: El patrón debe ser mayor de 18 años y no haber nacido antes de 1940.");
                model.addAttribute("tipoError", "otros");
                return "insertarPatronView";
            }

            // Comprobar si el patrón ya existe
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

            // Construcción del objeto patrón
            Patron patron = new Patron(
                nombre,
                apellidos,
                dni,
                fechaNac,
                fechaExp
            );

            // Inserción en el repositorio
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
     * Valida si un DNI español tiene la estructura correcta y su letra coincide con el cálculo oficial.
     *
     * @param dni DNI a validar.
     * @return true si el DNI es válido; false en caso contrario.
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
     * Valida si la edad corresponde con los requisitos del club:
     * mayor de 18 años y nacido a partir de 1940.
     *
     * @param fechaNacimiento Fecha de nacimiento del patrón.
     * @return true si la edad es válida; false si no cumple requisitos.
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
     * Valida si la fecha de expiración del título de patrón es posterior a la fecha actual.
     *
     * @param expiracionTituloPatron Fecha de expiración.
     * @return true si el título sigue vigente; false si ha caducado o es nulo.
     */
    private boolean esTituloValido(LocalDate expiracionTituloPatron) {
        if (expiracionTituloPatron == null) {
            return false;
        }
        return expiracionTituloPatron.isAfter(LocalDate.now());
    }

}
