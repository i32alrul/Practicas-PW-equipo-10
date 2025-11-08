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
                return jdbcTemplate.query(query, new RowMapper<Socio>() {
                    @Override
                    public Socio mapRow(ResultSet rs, int rowNum) throws SQLException {
                        return new Socio(
                            rs.getString("dni"),
                            rs.getString("nombre"),
                            rs.getString("apellidos"),
                            rs.getString("direccion"),
                            rs.getDate("fechaNacimiento").toLocalDate(),
                            rs.getDate("fechaInscripcion").toLocalDate(),
                            rs.getInt("idInscripcion"),
                            rs.getString("tipo_patron_embarcacion")
                        );
                    }
                });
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
                    socio.getDni(),
                    socio.getNombre(),
                    socio.getApellidos(),
                    socio.getDireccion(),
                    socio.getFechaNacimiento(),
                    socio.getFechaInscripcion(),
                    socio.getIdInscripcion(),
                    socio.getTipo_patron_embarcacion()
                );
                System.out.println("Query a ejecutar: " + query);
                System.out.println("Parámetros: " +
                    socio.getDni() + ", " +
                    socio.getNombre() + ", " +
                    socio.getApellidos() + ", " +
                    socio.getDireccion() + ", " +
                    socio.getFechaNacimiento() + ", " +
                    socio.getFechaInscripcion() + ", " +
                    socio.getIdInscripcion() + ", " +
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

    public boolean actualizarSocio(Socio socio) {
        try {
            String query = sqlQueries.getProperty("update-socio");
            if (query != null) {
                int result = jdbcTemplate.update(query,
                    socio.getNombre(),
                    socio.getApellidos(),
                    socio.getDireccion(),
                    socio.getFechaNacimiento(),
                    socio.getFechaInscripcion(),
                    socio.getTipo_patron_embarcacion(),
                    socio.getIdInscripcion(),
                    socio.getDni()
                );
                return result > 0;
            } else {
                System.err.println("Query 'update-socio' not found in sql.properties");
                return false;
            }
        } catch (DataAccessException exception) {
            System.err.println("Unable to update socio: " + exception.getMessage());
            throw new RuntimeException("Error updating socio", exception);
        }
    }

   
    public boolean eliminarSocio(String dni) {
        try {
            String query = sqlQueries.getProperty("delete-socio");
            if (query != null) {
                int result = jdbcTemplate.update(query, dni);
                return result > 0;
            } else {
                System.err.println("Query 'delete-socio' not found in sql.properties");
                return false;
            }
        } catch (DataAccessException exception) {
            System.err.println("Unable so delete socio: " + exception.getMessage());
            throw new RuntimeException("Error deleting socio", exception);
        }
    }
        /**
     * Obtiene un socio por su DNI.
     * @param dni DNI del socio a buscar
     * @return El socio encontrado o null si no existe
     */
    public Socio obtenerSocioPorDni(String dni) {
        try {
            String query = sqlQueries.getProperty("obtener-socio-por-dni");

            return jdbcTemplate.queryForObject(query, new RowMapper<Socio>() {
                @Override
                public Socio mapRow(ResultSet rs, int rowNum) throws SQLException {
                    return new Socio(
                        rs.getString("dni"),
                        rs.getString("nombre"),
                        rs.getString("apellidos"),
                        rs.getString("direccion"),
                        rs.getDate("fechaNacimiento").toLocalDate(),
                        rs.getDate("fechaInscripcion").toLocalDate(),
                        rs.getInt("idInscripcion"),
                        rs.getString("tipo_patron_embarcacion")
                    );
                }
            }, dni);
        } catch (org.springframework.dao.EmptyResultDataAccessException e) {
            // No se encontró ningún socio con ese DNI
            return null;
        } catch (DataAccessException exception) {
            System.err.println("Unable to retrieve socio by DNI: " + exception.getMessage());
            throw new RuntimeException("Error accessing socio data", exception);
        }
    }
     /**
     * Obtiene la lista de socios asociados a una inscripción específica.
     * @param idInscripcion Identificador de la inscripción.
     * @return Lista de socios que tienen ese idInscripcion.
     */
    public List<Socio> getSociosByInscripcionId(int idInscripcion) {
        try {
            String query = "SELECT dni, nombre, apellidos, direccion, fechaNacimiento, fechaInscripcion, idInscripcion, tipo_patron_embarcacion FROM socio WHERE idInscripcion = ?";

            return jdbcTemplate.query(query, new Object[]{idInscripcion}, new RowMapper<Socio>() {
                @Override
                public Socio mapRow(ResultSet rs, int rowNum) throws SQLException {
                    return new Socio(
                        rs.getString("dni"),
                        rs.getString("nombre"),
                        rs.getString("apellidos"),
                        rs.getString("direccion"),
                        rs.getDate("fechaNacimiento").toLocalDate(),
                        rs.getDate("fechaInscripcion").toLocalDate(),
                        rs.getInt("idInscripcion"),
                        rs.getString("tipo_patron_embarcacion")
                    );
                }
            });

        } catch (DataAccessException e) {
            System.err.println("❌ Error obteniendo socios por idInscripcion: " + e.getMessage());
            return java.util.Collections.emptyList();
        }
    }

}
