package es.uco.pw.practica1.model.domain.inscripcion;

public class Inscripcion {

    private TipoInscripcion tipo;
    private String dni;
    private int id;

    public Inscripcion()
    {
        this.tipo=TipoInscripcion.NONE;
        this.dni="";
        this.id=0;
    }

    public Inscripcion(TipoInscripcion tipo, String dni, int id)
    {
        this.tipo=tipo;
        this.dni=dni;
        this.id=id;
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


}


