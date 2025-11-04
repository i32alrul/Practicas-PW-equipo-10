package es.uco.pw.practica1.model.repository;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

import org.springframework.dao.DataAccessException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

import es.uco.pw.practica1.model.domain.embarcaciones.Embarcacion;
import es.uco.pw.practica1.model.domain.embarcaciones.TipoBarco;

@Repository
public class EmbarcacionRepository extends AbstractRepository {

    public EmbarcacionRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
        setSQLQueriesFileName("db/sql.properties");
    }

    // Obtiene todas las embarcaciones registradas
    public List<Embarcacion> obtenerEmbarcaciones() {
        try {
            String query = sqlQueries.getProperty("listar-embarcaciones");
            if (query != null) {
                return jdbcTemplate.query(query, new EmbarcacionRowMapper());
            } else {
                System.err.println("Query 'listar-embarcaciones' not found in sql.properties");
                return null;
            }
        } catch (DataAccessException exception) {
            System.err.println("Unable to retrieve embarcaciones: " + exception.getMessage());
            throw new RuntimeException("Error accessing embarcacion data", exception);
        }
    }

    // Inserta una nueva embarcación en la base de datos
    public boolean addEmbarcacion(Embarcacion embarcacion) {
        try {
            String query = sqlQueries.getProperty("insert-embarcacion");
            if (query != null) {
                int result = jdbcTemplate.update(query,
                    embarcacion.getMatricula(),
                    embarcacion.getNombre(),
                    embarcacion.getTipo().name(),
                    embarcacion.getDimensiones(),
                    embarcacion.getNumPlazas(),
                    embarcacion.getPatron()
                );
                return result > 0;
            } else {
                System.err.println("Query 'insert-embarcacion' not found in sql.properties");
                return false;
            }
        } catch (DataAccessException exception) {
            System.err.println("Unable to insert embarcacion: " + exception.getMessage());
            throw new RuntimeException("Error inserting embarcacion", exception);
        }
    }

    // Busca embarcaciones disponibles (no alquiladas actualmente)
    public List<Embarcacion> buscarDisponibles() {
        try {
            // puedes agregar esta query en sql.properties
            String query = sqlQueries.getProperty("buscar-embarcaciones-disponibles");

            // fallback en caso de que no esté definida en el archivo
            if (query == null) {
                query = "SELECT * FROM embarcacion WHERE matricula NOT IN (SELECT matriculaEmbarcacion FROM alquiler)";
            }

            return jdbcTemplate.query(query, new EmbarcacionRowMapper());

        } catch (DataAccessException exception) {
            System.err.println("Unable to search available embarcaciones: " + exception.getMessage());
            throw new RuntimeException("Error searching available embarcaciones", exception);
        }
    }

//Busca embarcaciones por tipo
    public List<Embarcacion> buscarPorTipo(String tipo) {
        try {
            String query = sqlQueries.getProperty("buscar-embarcaciones-por-tipo");

            if (query == null) {
                query = "SELECT * FROM embarcacion WHERE tipo = ?";
            }

            return jdbcTemplate.query(query, new EmbarcacionRowMapper(), tipo);

        } catch (DataAccessException exception) {
            System.err.println("Unable to search embarcaciones by type: " + exception.getMessage());
            throw new RuntimeException("Error searching embarcaciones by type", exception);
        }
    }

    //asigna un patrón a una embarcación
    public boolean asignarPatron(String matricula, String patronDni) {
        try {
            String query = sqlQueries.getProperty("asignar-patron-embarcacion");

            // Fallback en caso de que no esté definida en el archivo
            if (query == null) {
                query = "UPDATE embarcacion SET patron = ? WHERE matricula = ?";
            }

            int result = jdbcTemplate.update(query, patronDni, matricula);
            return result > 0;

        } catch (DataAccessException exception) {
            System.err.println("Unable to assign patron to embarcacion: " + exception.getMessage());
            throw new RuntimeException("Error assigning patron to embarcacion", exception);
        }
    }

    /**
     * ❌ Elimina una embarcación de la base de datos
     */
    public boolean eliminarEmbarcacion(String matricula) {
        try {
            String query = sqlQueries.getProperty("delete-embarcacion");

            // Fallback en caso de que no esté definida en el archivo
            if (query == null) {
                query = "DELETE FROM embarcacion WHERE matricula = ?";
            }

            int result = jdbcTemplate.update(query, matricula);
            return result > 0;

        } catch (DataAccessException exception) {
            System.err.println("Unable to delete embarcacion: " + exception.getMessage());
            throw new RuntimeException("Error deleting embarcacion", exception);
        }
    }

    /**
     * 🔍 Verifica si una embarcación está alquilada actualmente
     */
    public boolean estaAlquilada(String matricula) {
        try {
            String query = sqlQueries.getProperty("verificar-embarcacion-alquilada");

            // Fallback en caso de que no esté definida en el archivo
            if (query == null) {
                query = "SELECT COUNT(*) FROM alquiler WHERE matriculaEmbarcacion = ?";
            }

            Integer count = jdbcTemplate.queryForObject(query, Integer.class, matricula);
            return count != null && count > 0;

        } catch (DataAccessException exception) {
            System.err.println("Unable to check if embarcacion is rented: " + exception.getMessage());
            throw new RuntimeException("Error checking rental status", exception);
        }
    }

    /**
     * 📅 Verifica si una embarcación tiene reservas activas
     */
    public boolean tieneReservas(String matricula) {
        try {
            String query = sqlQueries.getProperty("verificar-embarcacion-reservas");

            // Fallback en caso de que no esté definida en el archivo  
            if (query == null) {
                // Nota: Ajustar esta query según el esquema real de tu tabla reservas
                query = "SELECT COUNT(*) FROM reserva WHERE embarcacion_matricula = ?";
            }

            Integer count = jdbcTemplate.queryForObject(query, Integer.class, matricula);
            return count != null && count > 0;

        } catch (DataAccessException exception) {
            System.err.println("Unable to check if embarcacion has reservations: " + exception.getMessage());
            // Si hay error en la query de reservas, asumir que no tiene para no bloquear
            return false;
        }
    }

    //mapper interno para convertir filas del ResultSet a objetos Embarcacion
    private static class EmbarcacionRowMapper implements RowMapper<Embarcacion> {
        @Override
        public Embarcacion mapRow(ResultSet rs, int rowNum) throws SQLException {
            Embarcacion embarcacion = new Embarcacion();
            embarcacion.setMatricula(rs.getString("matricula"));
            embarcacion.setNombre(rs.getString("nombre"));
            embarcacion.setTipo(TipoBarco.valueOf(rs.getString("tipo")));
            embarcacion.setDimensiones(rs.getInt("dimensiones"));
            embarcacion.setNumPlazas(rs.getInt("num_plazas"));
            embarcacion.setPatron(rs.getString("patron"));
            return embarcacion;
        }
    }
}
