package es.uco.pw.practica1.model.domain.alquiler;

public class Alquiler {

    private String titular;
    private String dniSocio;
    private int id;
    private String matriculaEmbarcacion;

    public Alquiler()
    {
        this.titular="";
        this.dniSocio="";
        this.id=0;
        this.matriculaEmbarcacion="";
    }

    public Alquiler(String titular, String dniSocio, int id, String matriculaEmbarcacion)
    {
        this.titular=titular;
        this.dniSocio=dniSocio;
        this.id=id;
        this.matriculaEmbarcacion=matriculaEmbarcacion;
    }

    public String getTitular() {
        return titular;
    }

    public void setTitular(String titular) {
        this.titular = titular;
    }

    public String getDniSocio() {
        return dniSocio;
    }

    public void setDniSocio(String dniSocio) {
        this.dniSocio = dniSocio;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getMatriculaEmbarcacion() {
        return matriculaEmbarcacion;
    }

    public void setMatriculaEmbarcacion(String matriculaEmbarcacion) {
        this.matriculaEmbarcacion = matriculaEmbarcacion;
    }


}
