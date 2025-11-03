package es.uco.pw.practica1.model.domain.socio;

import java.time.LocalDate;

public class Socio {

    private String dni;
    private String nombre;
    private String apellidos;
    private String direccion;
    private LocalDate fechaNacimiento;
    private LocalDate fechaInscripcion;
    private int idInscripcion;
    private String tipo_patron_embarcacion;

    public Socio()
    {
        this.dni = "";
        this.nombre = "";
        this.apellidos = "";
        this.direccion = "";
        this.fechaNacimiento = LocalDate.now();
        this.fechaInscripcion = LocalDate.now();
        this.idInscripcion = 0;
        this.tipo_patron_embarcacion = "";
    }

    public Socio(String dni, String nombre, String apellidos, String direccion, LocalDate fechaNacimiento, LocalDate fechaInscripcion,int idInscripcion, String tipo_patron_embarcacion)
    {
        this.dni = dni;
        this.nombre = nombre;
        this.apellidos = apellidos;
        this.direccion = direccion;
        this.fechaNacimiento = fechaNacimiento;
        this.fechaInscripcion = fechaInscripcion;
        this.idInscripcion = idInscripcion;
        this.tipo_patron_embarcacion = tipo_patron_embarcacion;
    }

    public String getDni() {
        return dni;
    }

    public void setDni(String dni) {
        this.dni = dni;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public String getApellidos() {
        return apellidos;
    }

    public void setApellidos(String apellidos) {
        this.apellidos = apellidos;
    }

    public String getDireccion() {
        return direccion;
    }

    public void setDireccion(String direccion) {
        this.direccion = direccion;
    }

    public LocalDate getFechaNacimiento() {
        return fechaNacimiento;
    }

    public void setFechaNacimiento(LocalDate fechaNacimiento) {
        this.fechaNacimiento = fechaNacimiento;
    }

    public LocalDate getFechaInscripcion() {
        return fechaInscripcion;
    }

    public void setFechaInscripcion(LocalDate fechaInscripcion) {
        this.fechaInscripcion = fechaInscripcion;
    }

    public int getIdInscripcion() {
        return idInscripcion;
    }

    public void setIdInscripcion(int idInscripcion) {
        this.idInscripcion = idInscripcion;
    }

    public String getTipo_patron_embarcacion() {
        return tipo_patron_embarcacion;
    }

    public void setTipo_patron_embarcacion(String tipo_patron_embarcacion) {
        this.tipo_patron_embarcacion = tipo_patron_embarcacion;
    }



}
