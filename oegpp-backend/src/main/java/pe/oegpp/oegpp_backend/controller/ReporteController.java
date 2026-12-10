
package pe.oegpp.oegpp_backend.controller;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import pe.oegpp.oegpp_backend.service.ReporteService;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/reportes")
@PreAuthorize("hasAuthority('REPORTES_VER')")
public class ReporteController {

    private final ReporteService reporteService;

    public ReporteController(ReporteService reporteService) {
        this.reporteService = reporteService;
    }

    @GetMapping("/resumen")
    public Map<String, Object> resumen() {
        return reporteService.resumen();
    }

    @GetMapping("/anios")
    public List<Integer> anios() {
        return reporteService.anios();
    }

    @GetMapping("/matriculas")
    public List<Map<String, Object>> matriculas(
            @RequestParam(required = false) Integer anio) {
        return reporteService.matriculasPorMes(
                anio != null ? anio : LocalDate.now().getYear());
    }

    @GetMapping("/certificados")
    public List<Map<String, Object>> certificados(
            @RequestParam(required = false) Integer anio) {
        return reporteService.certificadosPorMes(
                anio != null ? anio : LocalDate.now().getYear());
    }

    @GetMapping("/diplomas")
    public List<Map<String, Object>> diplomas(
            @RequestParam(required = false) Integer anio) {
        return reporteService.diplomasPorMes(
                anio != null ? anio : LocalDate.now().getYear());
    }

    @GetMapping("/culminaciones")
    public List<Map<String, Object>> culminaciones(
            @RequestParam(required = false) Integer anio) {
        return reporteService.culminacionesPorMes(
                anio != null ? anio : LocalDate.now().getYear());
    }
}
