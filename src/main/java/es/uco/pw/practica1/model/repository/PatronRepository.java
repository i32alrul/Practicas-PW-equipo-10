package es.uco.pw.practica1.model.repository;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

import org.springframework.dao.DataAccessException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;

import es.uco.pw.practica1.model.domain.patron.Patron;

import org.springframework.stereotype.Repository;

@Repository
public class PatronRepository extends AbstractRepository {

    public PatronRepository(JdbcTemplate jdbcTemplate){
        this.jdbcTemplate = jdbcTemplate;
    }

    public List<Patron> obtenerPatrones(){
        try{
            String query = sqlQueries.getProperty("listar-patrones");
            if(query != null){
                List<Patron> result = jdbcTemplate.query(query, new RowMapper<Patron>(){
                public Patron mapRow(ResultSet rs, int rowNumber) throws SQLException{
                    return new Patron(
                        rs.getString("nombre"),
                        rs.getString("apellidos"), 
                        rs.getString("dni"),
                        rs.getDate("fechanacimiento").toLocalDate(),           // ❌ ERROR: Tipo java.sql.Date
                        rs.getDate("expiracion_titulo_patron").toLocalDate()); // ❌ ERROR: Tipo java.sql.Date
                    };
                });
                return result;
            }
            else
                return null;
        }catch(DataAccessException exception){
            System.err.println("Unable to find students");
            exception.printStackTrace();
            return null;
        }
    }

    public boolean addPatron(Patron patron){
        try{
            String query = sqlQueries.getProperty("insertar-patron");
            if(query != null){
                int result = jdbcTemplate.update(query, 
                patron.getNombre());
                if (result>0)
                    return true;
                else
                    return false;
            }
            else
                return false;
            } catch(DataAccessException exception){
                System.err.println("Unable to insert student in the database");
            return false;
        }
    }

}
