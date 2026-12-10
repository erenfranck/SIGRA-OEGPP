package pe.oegpp.oegpp_backend.controller;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import pe.oegpp.oegpp_backend.dto.LibroResponse;
import pe.oegpp.oegpp_backend.entity.Libro;
import pe.oegpp.oegpp_backend.repository.LibroRepository;

import java.util.List;

@RestController
@RequestMapping("/api/libros")
public class LibroController {

    private final LibroRepository libroRepository;

    public LibroController(LibroRepository libroRepository) {
        this.libroRepository = libroRepository;
    }

    // GET /api/libros?tipo=CURSO -> los 6 libros de cursos; tipo=DIPLOMA -> los de diplomas; sin tipo, todos.
    @GetMapping
    @PreAuthorize("hasAnyAuthority('CERTIFICADOS_VER','DIPLOMAS_VER')")
    public List<LibroResponse> listar(@RequestParam(required = false) String tipo) {
        List<Libro> libros = (tipo != null && !tipo.isBlank())
                ? libroRepository.findByTipoOrderByNumeroAsc(tipo.trim().toUpperCase())
                : libroRepository.findAllByOrderByTipoAscNumeroAsc();
        return libros.stream().map(LibroResponse::de).toList();
    }
}