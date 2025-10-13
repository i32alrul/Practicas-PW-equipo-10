package es.uco.pw.practica1.model.socio;

import java.time.LocalDate;

public class Socio {

    private String DNI;
    private String nombre;
    private String apellidos;
    private String direccion;
    private LocalDate fechaNacimiento;
    private LocalDate fechaInscripcion;
    private String tipo_patron_embarcacion;

    public Socio()
    {
        this.DNI = "";
        this.nombre = "";
        this.apellidos = "";
        this.direccion = "";
        this.fechaNacimiento = LocalDate.now();
        this.fechaInscripcion = LocalDate.now();
        this.tipo_patron_embarcacion = "";
    }

    public String getDNI() {
        return DNI;
    }

    public void setDNI(String DNI) {
        this.DNI = DNI;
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

    public String getTipo_patron_embarcacion() {
        return tipo_patron_embarcacion;
    }

    public void setTipo_patron_embarcacion(String tipo_patron_embarcacion) {
        this.tipo_patron_embarcacion = tipo_patron_embarcacion;
    }



}
