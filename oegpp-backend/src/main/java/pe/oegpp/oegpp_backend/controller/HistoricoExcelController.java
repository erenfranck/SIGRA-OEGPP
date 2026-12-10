
package pe.oegpp.oegpp_backend.controller;

import org.springframework.http.MediaType;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.http.HttpStatus;

import pe.oegpp.oegpp_backend.service.HistoricoExcelService;

import java.io.IOException;
import java.util.List;

@RestController
@RequestMapping("/api/historico/excel")
public class HistoricoExcelController {

    private final HistoricoExcelService excelService;

    public HistoricoExcelController(HistoricoExcelService excelService) {
        this.excelService = excelService;
    }

    @PostMapping(
        value = "/previsualizar",
        consumes = MediaType.MULTIPART_FORM_DATA_VALUE
    )
    @PreAuthorize("hasAuthority('CERTIFICADOS_EMITIR')")
    public List<String> previsualizar(
            @RequestParam("archivo") MultipartFile archivo) {

        if (archivo.isEmpty()) {
            throw new ResponseStatusException(
                HttpStatus.BAD_REQUEST,
                "El archivo está vacío"
            );
        }

        String nombre = archivo.getOriginalFilename();

        if (nombre == null ||
                !nombre.toLowerCase().endsWith(".xlsx")) {
            throw new ResponseStatusException(
                HttpStatus.BAD_REQUEST,
                "Solo se permiten archivos .xlsx"
            );
        }

        try {
            return excelService.leerExcel(archivo);
        } catch (IOException | IllegalArgumentException e) {
            throw new ResponseStatusException(
                HttpStatus.BAD_REQUEST,
                "No se pudo leer el archivo Excel",
                e
            );
        }
    }
}
