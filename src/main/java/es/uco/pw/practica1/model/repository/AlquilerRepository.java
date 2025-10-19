package es.uco.pw.practica1.model.repository;

import java.sql.ResultSet;
import java.sql.SQLException;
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

    public List<Alquiler> obtenerAlquileres() {
        try {
            String query = sqlQueries.getProperty("listar-alquileres");
            if (query != null) {
                List<Alquiler> result = jdbcTemplate.query(query, new RowMapper<Alquiler>() {
                    @Override
                    public Alquiler mapRow(ResultSet rs, int rowNumber) throws SQLException {
                        return new Alquiler(
                            rs.getString("titular"),
                            rs.getString("dniSocio"),
                            rs.getInt("id"),
                            rs.getString("matriculaEmbarcacion")
                        );
                    }
                });
                return result;
            } else {
                return null;
            }
        } catch (DataAccessException exception) {
            System.err.println(" Unable to retrieve rentals: " + exception.getMessage());
            throw new RuntimeException("Error accessing rental data", exception);
        }
    }
    public boolean addAlquiler(Alquiler alquiler) {
        try {
            String query = sqlQueries.getProperty("insert-alquiler");
            if (query != null) {
                int result = jdbcTemplate.update(query,
                    alquiler.getId(),
                    alquiler.getTitular(),
                    alquiler.getDniSocio(),
                    alquiler.getMatriculaEmbarcacion()
                );
                return result > 0;
            } else {
                return false;
            }
        } catch (DataAccessException exception) {
            System.err.println("Unable to insert rental: " + exception.getMessage());
            throw new RuntimeException("Error inserting rental", exception);
        }
    }
}
