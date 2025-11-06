package es.uco.pw.practica1.model.repository;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

import org.springframework.dao.DataAccessException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

import es.uco.pw.practica1.model.domain.inscripcion.Inscripcion;
import es.uco.pw.practica1.model.domain.inscripcion.TipoInscripcion;

@Repository
public class InscripcionRepository extends AbstractRepository {

    public InscripcionRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
        setSQLQueriesFileName("db/sql.properties");
    }

    public List<Inscripcion> obtenerInscripciones() {
        try {
            String query = sqlQueries.getProperty("listar-inscripciones");
            if (query != null) {
                List<Inscripcion> result = jdbcTemplate.query(query, new RowMapper<Inscripcion>() {
                    @Override
                    public Inscripcion mapRow(ResultSet rs, int rowNum) throws SQLException {
                        return new Inscripcion(
                            TipoInscripcion.valueOf(rs.getString("tipo")),
                            rs.getString("dni"),
                            rs.getInt("id"),
                            rs.getDouble("cuota")
                        );
                    }
                });
                return result;
            } else {
                System.err.println("Query 'listar-inscripciones' not found in sql.properties");
                return null;
            }
        } catch (DataAccessException exception) {
            System.err.println("Unable to retrieve inscripciones: " + exception.getMessage());
            throw new RuntimeException("Error accessing inscripcion data", exception);
        }
    }

    public boolean addInscripcion(Inscripcion inscripcion) {
        try {
            String query = sqlQueries.getProperty("insert-inscripcion");
            if (query != null) {
                int result = jdbcTemplate.update(query,
                    inscripcion.getId(),
                    inscripcion.getDni(),
                    inscripcion.getTipo().name(),
                    inscripcion.getCuota()

                );
                return result > 0;
            } else {
                System.err.println("Query 'insert-inscripcion' not found in sql.properties");
                return false;
            }
        } catch (DataAccessException exception) {
            System.err.println("Unable to insert inscripcion: " + exception.getMessage());
            throw new RuntimeException("Error inserting inscripcion", exception);
        }
    }

    public Inscripcion getInscripcionById(int id) {
        try {
            String query = sqlQueries.getProperty("listar-inscripcion-by-id");
            if (query != null) {
                return jdbcTemplate.queryForObject(
                    query,
                    new Object[]{id},
                    (rs, rowNum) -> {
                        Inscripcion inscripcion = new Inscripcion();
                        inscripcion.setId(rs.getInt("id"));
                        inscripcion.setDni(rs.getString("dni"));
                        inscripcion.setTipo(TipoInscripcion.valueOf(rs.getString("tipo")));
                        inscripcion.setCuota(rs.getDouble("cuota"));
                        return inscripcion;
                    }
                );
            } else {
                System.err.println("Query 'select-inscripcion-by-id' not found in sql.properties");
                return null;
            }
        } catch (DataAccessException exception) {
            System.err.println("Unable to retrieve inscripcion: " + exception.getMessage());
            throw new RuntimeException("Error retrieving inscripcion", exception);
        }
    }

    public boolean updateInscripcion(Inscripcion inscripcion) {
        try {
            String query = sqlQueries.getProperty("update-inscripcion");
            if (query != null) {
                int result = jdbcTemplate.update(
                    query,
                    inscripcion.getDni(),
                    inscripcion.getTipo().name(),
                    inscripcion.getId(), // suponiendo que se actualiza por id
                    inscripcion.getCuota()
                );
                return result > 0;
            } else {
                System.err.println("Query 'update-inscripcion' not found in sql.properties");
                return false;
            }
        } catch (DataAccessException exception) {
            System.err.println("Unable to update inscripcion: " + exception.getMessage());
            throw new RuntimeException("Error updating inscripcion", exception);
        }
    }

    public int obtenerMaxId() {
        try {
            String query = "SELECT COALESCE(MAX(id), 0) FROM inscripcion";
            return jdbcTemplate.queryForObject(query, Integer.class);
        } catch (DataAccessException e) {
            System.err.println("Error al obtener el máximo ID: " + e.getMessage());
            return 0; // Si no hay registros aún
        }
    }



}
