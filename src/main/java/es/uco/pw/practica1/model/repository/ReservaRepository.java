package es.uco.pw.practica1.model.repository;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;
import java.sql.Date;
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
     * Obtiene todas las reservas registradas.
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
                        reserva.setDniSocio(rs.getString("dniSocio")); // ✅ ahora se muestra el socio
                        reserva.setPrecio(rs.getDouble("precio"));     // ✅ también mostramos el precio
                        return reserva;
                    }
                });
            } else {
                System.err.println("❌ Query 'listar-reservas' no encontrada en sql.properties");
                return null;
            }
        } catch (DataAccessException e) {
            System.err.println("⚠️ Error al recuperar reservas: " + e.getMessage());
            throw new RuntimeException("Error al acceder a los datos de reservas", e);
        }
    }

    /**
     * Inserta una nueva reserva en la base de datos.
     */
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
                    reserva.getPrecio()
                );

                return result > 0;
            } else {
                System.err.println("❌ Query 'insert-reserva' no encontrada en sql.properties");
                return false;
            }
        } catch (DataAccessException e) {
            System.err.println("⚠️ Error al insertar reserva: " + e.getMessage());
            throw new RuntimeException("Error al insertar reserva", e);
        }
    }

    /**
     * Actualiza una reserva existente.
     */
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
                    reserva.getPrecio()
                );
                return result > 0;
            } else {
                System.err.println("❌ Query 'update-reserva' no encontrada en sql.properties");
                return false;
            }
        } catch (DataAccessException e) {
            System.err.println("⚠️ Error al actualizar reserva: " + e.getMessage());
            throw new RuntimeException("Error al actualizar reserva", e);
        }
    }

    /**
     * Elimina una reserva por su ID.
     */
    public boolean eliminarReserva(int id) {
        try {
            String query = sqlQueries.getProperty("delete-reserva");
            if (query != null) {
                int result = jdbcTemplate.update(query, id);
                return result > 0;
            } else {
                System.err.println("❌ Query 'delete-reserva' no encontrada en sql.properties");
                return false;
            }
        } catch (DataAccessException e) {
            System.err.println("⚠️ Error al eliminar reserva: " + e.getMessage());
            throw new RuntimeException("Error al eliminar reserva", e);
        }
    }
    
}
