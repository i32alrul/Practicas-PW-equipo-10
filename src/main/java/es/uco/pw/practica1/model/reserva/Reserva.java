package es.uco.pw.practica1.model.reserva;
import java.time.LocalDate;


public class Reserva {

    private LocalDate fechaReserva;
    private int plazas;
    private String proposito;
    private int id;
    private String patron;

    public Reserva()
    {
        this.fechaReserva=LocalDate.now();
        this.plazas=0;
        this.proposito="";
        this.id=0;
        this.patron="";
    }

    public LocalDate getFechaReserva() {
        return fechaReserva;
    }

    public void setFechaReserva(LocalDate fechaReserva) {
        this.fechaReserva = fechaReserva;
    }

    public int getPlazas() {
        return plazas;
    }

    public void setPlazas(int plazas) {
        this.plazas = plazas;
    }

    public String getProposito() {
        return proposito;
    }

    public void setProposito(String proposito) {
        this.proposito = proposito;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getPatron() {
        return patron;
    }

    public void setPatron(String patron) {
        this.patron = patron;
    }

    

}
