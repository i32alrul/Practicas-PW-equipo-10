package es.uco.pw.practica1.model.domain.inscripcion;

import es.uco.pw.practica1.model.domain.socio.Socio;
import java.util.ArrayList;
import java.util.List;

public class Inscripcion {

    private TipoInscripcion tipo;
    private String dni;
    private int id;
    private List<Socio> familiares; // familiares añadidos
    private double cuota; // cuota total de la inscripción

    public Inscripcion()
    {
        this.tipo=TipoInscripcion.NONE;
        this.dni="";
        this.id=0;
        this.familiares = new ArrayList<>();
        this.cuota = 0;

    }

    public Inscripcion(TipoInscripcion tipo, String dni, int id, double cuota)
    {
        this.tipo=tipo;
        this.dni=dni;
        this.id=id;
        this.familiares = new ArrayList<>();
        this.cuota = cuota;
    }

    public TipoInscripcion getTipo() {
        return tipo;
    }

    public void setTipo(TipoInscripcion tipo) {
        this.tipo = tipo;
    }

    public String getDni() {
        return dni;
    }

    public void setDni(String dni) {
        this.dni = dni;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }
    public List<Socio> getFamiliares() {
        return familiares;
    }

    public void setFamiliares(List<Socio> familiares) {
        this.familiares = familiares;
    }

    public double getCuota() {
        return cuota;
    }

    public void setCuota(double cuota) {
        this.cuota = cuota;
    }

}


