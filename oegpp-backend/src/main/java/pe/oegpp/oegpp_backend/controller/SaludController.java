
package pe.oegpp.oegpp_backend.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class SaludController {

    @GetMapping("/api/salud")
    public String comprobarSalud() {
        return "El backend de OEGPP funciona correctamente";
    }
}
