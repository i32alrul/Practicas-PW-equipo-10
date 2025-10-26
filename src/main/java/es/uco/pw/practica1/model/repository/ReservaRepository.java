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

    /**
     * Obtiene todas las reservas registradas en la base de datos.
     */
    public List<Reserva> obtenerReservas() {
        try {
            String query = sqlQueries.getProperty("listar-reservas");
            if (query != null) {
                return jdbcTemplate.query(query, new RowMapper<Reserva>() {
                    @Override
                    public Reserva mapRow(ResultSet rs, int rowNum) throws SQLException {
                        Reserva reserva = new Reserva();
                        reserva.setId(rs.getInt("id"));
                        reserva.setFechaReserva(
                            rs.getDate("fechaReserva") != null
                                ? rs.getDate("fechaReserva").toLocalDate()
                                : LocalDate.now()
                        );
                        reserva.setPlazas(rs.getInt("plazas"));
                        reserva.setProposito(rs.getString("proposito"));
                        reserva.setPatron(rs.getString("patron"));
                        return reserva;
                    }
                });
            } else {
                throw new RuntimeException("Query 'listar-reservas' no encontrada en sql.properties");
            }
        } catch (DataAccessException e) {
            System.err.println(" Error al obtener reservas: " + e.getMessage());
            throw new RuntimeException("Error accessing reservation data", e);
        }
    }

    /**
     * Inserta una nueva reserva en la base de datos.
     */
    public boolean addReserva(Reserva reserva) {
        try {
            String query = sqlQueries.getProperty("insert-reserva");
            int result = jdbcTemplate.update(query,
                reserva.getId(),
                reserva.getFechaReserva(),
                reserva.getPlazas(),
                reserva.getProposito(),
                reserva.getPatron()
            );
            return result > 0;
        } catch (DataAccessException e) {
            System.err.println("❌ Error al insertar reserva: " + e.getMessage());
            throw new RuntimeException("Error inserting reservation", e);
        }
    }

    /**
     * Actualiza una reserva existente.
     */
    public boolean actualizarReserva(Reserva reserva) {
        try {
            String query = sqlQueries.getProperty("update-reserva");
            int result = jdbcTemplate.update(query,
                reserva.getFechaReserva(),
                reserva.getPlazas(),
                reserva.getProposito(),
                reserva.getPatron(),
                reserva.getId()
            );
            return result > 0;
        } catch (DataAccessException e) {
            System.err.println(" Error al actualizar reserva: " + e.getMessage());
            throw new RuntimeException("Error updating reservation", e);
        }
    }

    /**
     * Elimina una reserva por su ID.
     */
    public boolean eliminarReserva(int id) {
        try {
            String query = sqlQueries.getProperty("delete-reserva");
            int result = jdbcTemplate.update(query, id);
            return result > 0;
        } catch (DataAccessException e) {
            System.err.println(" Error al eliminar reserva: " + e.getMessage());
            throw new RuntimeException("Error deleting reservation", e);
        }
    }
}
