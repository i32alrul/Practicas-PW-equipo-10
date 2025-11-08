package es.uco.pw.practica1.model.repository;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;

import org.springframework.dao.DataAccessException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

import es.uco.pw.practica1.model.domain.patron.Patron;

@Repository
public class PatronRepository extends AbstractRepository {

    public PatronRepository(JdbcTemplate jdbcTemplate){
        this.jdbcTemplate = jdbcTemplate;
        setSQLQueriesFileName("db/sql.properties");
    }

    public List<Patron> obtenerPatrones(){
        try{
            String query = sqlQueries.getProperty("listar-patrones");
            if(query != null){
                List<Patron> result = jdbcTemplate.query(query, new RowMapper<Patron>(){
                    @Override
                    public Patron mapRow(ResultSet rs, int rowNumber) throws SQLException{
                        return new Patron(
                            rs.getString("nombre"),
                            rs.getString("apellidos"), 
                            rs.getString("dni"),
                            rs.getDate("fechanacimiento") != null ? rs.getDate("fechanacimiento").toLocalDate() : LocalDate.now(),
                            rs.getDate("expiracion_titulo_patron") != null ? rs.getDate("expiracion_titulo_patron").toLocalDate() : LocalDate.now());
                    }
                });
                return result;
            }
            else
                return null;
        }catch(DataAccessException exception){
            System.err.println("Unable to find patrones: " + exception.getMessage());
            throw new RuntimeException("Error accessing patron data", exception);
        }
    }

   public boolean addPatron(Patron patron) {
    try {
        String query = sqlQueries.getProperty("insert-patron");
        System.out.println("🧩 Insertando patrón: " + patron.getDni() + " con query = " + query);

        if (query != null) {
            int result = jdbcTemplate.update(query,
                patron.getDni(),
                patron.getNombre(),
                patron.getApellidos(),
                patron.getFechanacimiento(),
                patron.getExpiracionTituloPatron()
            );

            System.out.println("sPatrón insertado correctamente, filas afectadas: " + result);
            return result > 0;
        } else {
            System.err.println(" Query 'insert-patron' no encontrada en sql.properties");
            return false;
        }
    } catch (DataAccessException e) {
        System.err.println(" Error insertando patrón: " + e.getMessage());
        return false;
    }
}

}
