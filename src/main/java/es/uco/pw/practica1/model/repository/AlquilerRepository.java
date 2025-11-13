package es.uco.pw.practica1.model.repository;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Date;
import java.util.List;

import org.springframework.dao.DataAccessException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

import es.uco.pw.practica1.model.domain.alquiler.Alquiler;

@Repository
public class AlquilerRepository extends AbstractRepository {

    public AlquilerRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
        setSQLQueriesFileName("db/sql.properties");
    }

    /**
     * 🔍 Obtener todos los alquileres
     */
    public List<Alquiler> obtenerAlquileres() {
        try {
            String query = sqlQueries.getProperty("listar-alquileres");
            if (query != null) {
                return jdbcTemplate.query(query, new RowMapper<Alquiler>() {
                    @Override
                    public Alquiler mapRow(ResultSet rs, int rowNumber) throws SQLException {
                        Alquiler alquiler = new Alquiler();
                        alquiler.setId(rs.getInt("id"));
                        alquiler.setTitular(rs.getString("titular"));
                        alquiler.setDniSocio(rs.getString("dniSocio"));
                        alquiler.setMatriculaEmbarcacion(rs.getString("matriculaEmbarcacion"));
                        alquiler.setFechaInicio(rs.getDate("fechaInicio").toLocalDate());
                        alquiler.setFechaFin(rs.getDate("fechaFin").toLocalDate());
                        alquiler.setNumPersonas(rs.getInt("numPersonas"));
                        alquiler.setPrecio(rs.getDouble("precio"));
                        return alquiler;
                    }
                });
            } else {
                System.err.println("❌ Query 'listar-alquileres' not found in sql.properties");
                return null;
            }
        } catch (DataAccessException exception) {
            System.err.println("⚠️ Unable to retrieve rentals: " + exception.getMessage());
            throw new RuntimeException("Error accessing rental data", exception);
        }
    }

    /**
     * 💾 Insertar un nuevo alquiler
     */
    public boolean addAlquiler(Alquiler alquiler) {
        try {
            String query = sqlQueries.getProperty("insert-alquiler");
            if (query != null) {

                // ✅ Insert con todos los campos necesarios
                int result = jdbcTemplate.update(query,
                    alquiler.getTitular(),
                    alquiler.getDniSocio(),
                    alquiler.getMatriculaEmbarcacion(),
                    Date.valueOf(alquiler.getFechaInicio()),
                    Date.valueOf(alquiler.getFechaFin()),
                    alquiler.getNumPersonas(),
                    alquiler.getPrecio()
                );

                return result > 0;
            } else {
                System.err.println("❌ Query 'insert-alquiler' not found in sql.properties");
                return false;
            }
        } catch (DataAccessException exception) {
            System.err.println("⚠️ Unable to insert rental: " + exception.getMessage());
            throw new RuntimeException("Error inserting rental", exception);
        }
    }
    
}
