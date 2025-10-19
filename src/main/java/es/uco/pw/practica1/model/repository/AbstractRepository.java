package es.uco.pw.practica1.model.repository;

import java.io.IOException;
import java.io.InputStream;
import java.util.Properties;
import org.springframework.jdbc.core.JdbcTemplate;


public abstract class AbstractRepository {

    protected JdbcTemplate jdbcTemplate;
    protected Properties sqlQueries;
    protected String sqlQueriesFileName;

    public void setSQLQueriesFileName(String sqlQueriesFileName) {
        this.sqlQueriesFileName = sqlQueriesFileName;
        createProperties();
    }

    private void createProperties() {
        sqlQueries = new Properties();
        try (InputStream inputStream = getClass().getClassLoader().getResourceAsStream(sqlQueriesFileName)) {
            if (inputStream != null) {
                sqlQueries.load(inputStream);
                System.out.println(" SQL properties loaded successfully: " + sqlQueriesFileName);
            } else {
                System.err.println(" Could not find " + sqlQueriesFileName + " in resources folder");
            }
        } catch (IOException e) {
            System.err.println("Error loading SQL queries from " + sqlQueriesFileName);
            e.printStackTrace();
        }
    }
}
