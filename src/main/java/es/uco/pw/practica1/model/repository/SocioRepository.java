package es.uco.pw.practica1.model.repository;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;

import org.springframework.dao.DataAccessException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

import es.uco.pw.practica1.model.domain.socio.Socio;

@Repository
public class SocioRepository extends AbstractRepository {

    public SocioRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
        setSQLQueriesFileName("db/sql.properties");
    }

    public List<Socio> obtenerSocios() {
        try {
            String query = sqlQueries.getProperty("listar-socios");
            if (query != null) {
                List<Socio> result = jdbcTemplate.query(query, new RowMapper<Socio>() {
                    @Override
                    public Socio mapRow(ResultSet rs, int rowNum) throws SQLException {
                        return new Socio(
                            rs.getString("dni"),
                            rs.getString("nombre"),
                            rs.getString("apellidos"),
                            rs.getString("direccion"),
                            rs.getDate("fechaNacimiento").toLocalDate(),
                            rs.getDate("fechaInscripcion").toLocalDate(),
                            rs.getString("tipo_patron_embarcacion")
                        );
                    }
                });
                return result;
            } else {
                System.err.println("Query 'listar-socios' not found in sql.properties");
                return null;
            }
        } catch (DataAccessException exception) {
            System.err.println("Unable to retrieve socios: " + exception.getMessage());
            throw new RuntimeException("Error accessing socio data", exception);
        }
    }

    public boolean addSocio(Socio socio) {
        try {
            String query = sqlQueries.getProperty("insert-socio");
            if (query != null) {
                int result = jdbcTemplate.update(query,
                    socio.getdni(),
                    socio.getNombre(),
                    socio.getApellidos(),
                    socio.getDireccion(),
                    socio.getFechaNacimiento(),
                    socio.getFechaInscripcion(),
                    socio.getTipo_patron_embarcacion()
                );
                return result > 0;
            } else {
                System.err.println("Query 'insert-socio' not found in sql.properties");
                return false;
            }
        } catch (DataAccessException exception) {
            System.err.println("Unable to insert socio: " + exception.getMessage());
            throw new RuntimeException("Error inserting socio", exception);
        }
    }

public Socio getSocioByDni(String dni) {
    try {
        String query = "SELECT * FROM socio WHERE dni = ?";
        return jdbcTemplate.queryForObject(query,
            (rs, rowNum) -> new Socio(
                rs.getString("dni"),
                rs.getString("nombre"),
                rs.getString("apellidos"),
                rs.getString("direccion"),
                rs.getDate("fechaNacimiento").toLocalDate(),
                rs.getDate("fechaInscripcion").toLocalDate(),
                rs.getString("tipo_patron_embarcacion")
            ),
            dni // <- argumento directamente, ya no en Object[]
        );
    } catch (org.springframework.dao.EmptyResultDataAccessException e) {
        // No se encontró el socio
        return null;
    } catch (DataAccessException exception) {
        System.err.println("Unable to retrieve socio by DNI: " + exception.getMessage());
        throw new RuntimeException("Error accessing socio data", exception);
    }
}

}
