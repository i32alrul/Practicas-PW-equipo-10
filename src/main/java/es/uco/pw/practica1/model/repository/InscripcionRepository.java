package es.uco.pw.practica1.model.repository;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.PreparedStatement;
import java.sql.Statement;
import java.util.List;

import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DataAccessException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

import es.uco.pw.practica1.model.domain.inscripcion.Inscripcion;
import es.uco.pw.practica1.model.domain.inscripcion.TipoInscripcion;

@Repository
public class InscripcionRepository extends AbstractRepository {

    private final SocioRepository socioRepository;

    public InscripcionRepository(JdbcTemplate jdbcTemplate, SocioRepository socioRepository) {
        this.jdbcTemplate = jdbcTemplate;
        this.socioRepository = socioRepository;
        setSQLQueriesFileName("db/sql.properties");
    }

    // Obtener todas las inscripciones
    public List<Inscripcion> obtenerInscripciones() {
        try {
            String query = sqlQueries.getProperty("listar-inscripciones");
            if (query != null) {
                return jdbcTemplate.query(query, new RowMapper<Inscripcion>() {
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
            } else {
                System.err.println("❌ Query 'listar-inscripciones' no encontrada en sql.properties");
                return null;
            }
        } catch (DataAccessException exception) {
            System.err.println("⚠️ Error al recuperar inscripciones: " + exception.getMessage());
            throw new RuntimeException("Error al acceder a los datos de inscripción", exception);
        }
    }

    // Insertar nueva inscripción
   public boolean addInscripcion(Inscripcion inscripcion) {
        try {
            String query = sqlQueries.getProperty("insert-inscripcion");
            if (query != null) {
                KeyHolder keyHolder = new GeneratedKeyHolder();

                int result = jdbcTemplate.update(connection -> {
                    PreparedStatement ps = connection.prepareStatement(query, Statement.RETURN_GENERATED_KEYS);
                    ps.setString(1, inscripcion.getDni());
                    ps.setString(2, inscripcion.getTipo().name());
                    ps.setDouble(3, inscripcion.getCuota());
                    return ps;
                }, keyHolder);

                if (result > 0) {
                    // ✅ Recuperar el ID generado
                    Number generatedId = keyHolder.getKey();
                    if (generatedId != null) {
                        inscripcion.setId(generatedId.intValue());
                    }
                    return true;
                } else {
                    return false;
                }
            } else {
                System.err.println("❌ Query 'insert-inscripcion' no encontrada en sql.properties");
                return false;
            }
        } catch (DataAccessException exception) {
            System.err.println("⚠️ Error al insertar inscripción: " + exception.getMessage());
            throw new RuntimeException("Error al insertar inscripción", exception);
        }
    }

    // Obtener inscripción por ID (ahora incluye familiares)
    public Inscripcion getInscripcionById(int id) {
        try {
            String query = sqlQueries.getProperty("listar-inscripcion-by-id");
            if (query != null) {
                Inscripcion inscripcion = jdbcTemplate.queryForObject(
                    query,
                    new Object[]{id},
                    (rs, rowNum) -> {
                        Inscripcion i = new Inscripcion();
                        i.setId(rs.getInt("id"));
                        i.setDni(rs.getString("dni"));
                        i.setTipo(TipoInscripcion.valueOf(rs.getString("tipo")));
                        i.setCuota(rs.getDouble("cuota"));
                        return i;
                    }
                );

                // ✅ Cargar familiares asociados y recalcular la cuota
                inscripcion.setFamiliares(socioRepository.getSociosByInscripcionId(id));
                inscripcion.recalcularCuota();

                return inscripcion;
            } else {
                System.err.println("❌ Query 'listar-inscripcion-by-id' no encontrada en sql.properties");
                return null;
            }
        } catch (DataAccessException exception) {
            System.err.println("⚠️ Error al recuperar inscripción: " + exception.getMessage());
            throw new RuntimeException("Error al recuperar inscripción", exception);
        }
    }

    // Actualizar inscripción
    public boolean updateInscripcion(Inscripcion inscripcion) {
        try {
            String query = sqlQueries.getProperty("update-inscripcion");
            if (query != null) {
                int result = jdbcTemplate.update(
                    query,
                    inscripcion.getDni(),
                    inscripcion.getTipo().name(),
                    inscripcion.getCuota(),  // cuota
                    inscripcion.getId()       // id (WHERE)
                );

                System.out.println("✅ Actualizando inscripción: ID=" + inscripcion.getId() +
                                   ", DNI=" + inscripcion.getDni() +
                                   ", Tipo=" + inscripcion.getTipo().name() +
                                   ", Cuota=" + inscripcion.getCuota());
                return result > 0;
            } else {
                System.err.println("❌ Query 'update-inscripcion' no encontrada en sql.properties");
                return false;
            }
        } catch (DataAccessException exception) {
            System.err.println("⚠️ Error al actualizar inscripción: " + exception.getMessage());
            throw new RuntimeException("Error al actualizar inscripción", exception);
        }
    }


}
