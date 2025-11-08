package es.uco.pw.practica1.model.repository;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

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

    @Autowired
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
                int result = jdbcTemplate.update(query,
                    inscripcion.getId(),
                    inscripcion.getDni(),
                    inscripcion.getTipo().name(),
                    inscripcion.getCuota()
                );
                return result > 0;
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

    // Obtener el máximo ID de inscripción
    public int obtenerMaxId() {
        try {
            String query = "SELECT COALESCE(MAX(id), 0) FROM inscripcion";
            return jdbcTemplate.queryForObject(query, Integer.class);
        } catch (DataAccessException e) {
            System.err.println("⚠️ Error al obtener el máximo ID: " + e.getMessage());
            return 0; // Si no hay registros aún
        }
    }
}
