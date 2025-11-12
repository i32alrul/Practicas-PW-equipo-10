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
                System.err.println("Query 'listar-reservas' not found in sql.properties");
                return null;
            }
        } catch (DataAccessException e) {
            System.err.println("Unable to retrieve reservations: " + e.getMessage());
            throw new RuntimeException("Error accessing reservation data", e);
        }
    }

    public boolean addReserva(Reserva reserva) {
    try {
        String query = sqlQueries.getProperty("insert-reserva");

            if (query != null) {
                // Calcula el precio automáticamente antes de guardar
                reserva.calcularPrecio();

                int result = jdbcTemplate.update(query,
                    java.sql.Date.valueOf(reserva.getFechaReserva()),
                    reserva.getPlazas(),
                    reserva.getProposito(),
                    reserva.getPatron(),
                    reserva.getDniSocio(),
                    reserva.getPrecio() // ✅ ahora pasamos también el precio
                );

                return result > 0;
            } else {
                System.err.println("❌ Query 'insert-reserva' not found in sql.properties");
                return false;
            }
        } catch (DataAccessException e) {
            System.err.println("⚠️ Error inserting reserva: " + e.getMessage());
            throw new RuntimeException("Error inserting reserva", e);
        }
    }

    public boolean actualizarReserva(Reserva reserva) {
        try {
            String query = sqlQueries.getProperty("update-reserva");
            if (query != null) {
                int result = jdbcTemplate.update(query,
                java.sql.Date.valueOf(reserva.getFechaReserva()),
                reserva.getPlazas(),
                reserva.getProposito(),
                reserva.getPatron(),
                reserva.getDniSocio(),
                reserva.getPrecio()  // Nuevo campo
            );
                return result > 0;
            } else {
                System.err.println("Query 'update-reserva' not found in sql.properties");
                return false;
            }
        } catch (DataAccessException e) {
            System.err.println("Unable to update reservation: " + e.getMessage());
            throw new RuntimeException("Error updating reservation", e);
        }
    }

    public boolean eliminarReserva(int id) {
        try {
            String query = sqlQueries.getProperty("delete-reserva");
            if (query != null) {
                int result = jdbcTemplate.update(query, id);
                return result > 0;
            } else {
                System.err.println("Query 'delete-reserva' not found in sql.properties");
                return false;
            }
        } catch (DataAccessException e) {
            System.err.println("Unable to delete reservation: " + e.getMessage());
            throw new RuntimeException("Error deleting reservation", e);
        }
    }


}
