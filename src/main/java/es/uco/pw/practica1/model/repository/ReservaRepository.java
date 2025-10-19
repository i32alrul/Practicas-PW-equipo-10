package es.uco.pw.practica1.model.repository;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;

import org.springframework.dao.DataAccessException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

import es.uco.pw.practica1.model.domain.reserva.Reserva;

@Repository
public class ReservaRepository extends AbstractRepository {

    public ReservaRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
        setSQLQueriesFileName("db/sql.properties");
    }

    public List<Reserva> obtenerReservas() {
        try {
            String query = sqlQueries.getProperty("listar-reservas");
            if (query != null) {
                List<Reserva> result = jdbcTemplate.query(query, new RowMapper<Reserva>() {
                    @Override
                    public Reserva mapRow(ResultSet rs, int rowNumber) throws SQLException {
                        return new Reserva(
                            rs.getDate("fechaReserva") != null ? rs.getDate("fechaReserva").toLocalDate() : LocalDate.now(),
                            rs.getInt("plazas"),
                            rs.getString("proposito"),
                            rs.getInt("id"),
                            rs.getString("patron")
                        );
                    }
                });
                return result;
            } else {
                return null;
            }
        } catch (DataAccessException exception) {
            System.err.println("Unable to retrieve reservations: " + exception.getMessage());
            throw new RuntimeException("Error accessing reservation data", exception);
        }
    }

    public boolean addReserva(Reserva reserva) {
        try {
            String query = sqlQueries.getProperty("insert-reserva");
            if (query != null) {
                int result = jdbcTemplate.update(query,
                    reserva.getId(),
                    reserva.getFechaReserva(),
                    reserva.getPlazas(),
                    reserva.getProposito(),
                    reserva.getPatron()
                );
                return result > 0;
            } else {
                return false;
            }
        } catch (DataAccessException exception) {
            System.err.println("Unable to insert reservation: " + exception.getMessage());
            throw new RuntimeException("Error inserting reservation", exception);
        }
    }
}