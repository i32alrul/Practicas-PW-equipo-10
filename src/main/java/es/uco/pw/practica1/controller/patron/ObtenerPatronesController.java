package es.uco.pw.practica1.controller.patron;

import java.util.List;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.servlet.ModelAndView;

import es.uco.pw.practica1.model.domain.patron.Patron;
import es.uco.pw.practica1.model.repository.PatronRepository;



@Controller

public class ObtenerPatronesController {
    PatronRepository patronRepository;
        
    public ObtenerPatronesController(PatronRepository patronRepository){
        this.patronRepository = patronRepository;
        String sqlQueriesFileName = "./src/main/resources/db/sql.properties";
        this.patronRepository.setSQLQueriesFileName(sqlQueriesFileName);
    }

    @GetMapping("/verPatrones")
    public ModelAndView obtenerPatrones(){
        // Student student = studentRepository.findStudentById(id);            
        List<Patron> patrones = patronRepository.obtenerPatrones();
        ModelAndView model = new ModelAndView("obtenerPatronesView.html");
        model.addObject("patrones", patrones);
        return model;
    }

}
