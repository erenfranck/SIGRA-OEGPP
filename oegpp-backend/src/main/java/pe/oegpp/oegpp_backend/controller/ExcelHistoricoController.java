package pe.oegpp.oegpp_backend.controller;

import pe.oegpp.oegpp_backend.service.ExcelHistoricoService;
import pe.oegpp.oegpp_backend.service.ExcelHistoricoImportacionService;
import pe.oegpp.oegpp_backend.service.ExcelHistoricoValidacionService;
import pe.oegpp.oegpp_backend.service.ExcelHistoricoVerificacionService;

import org.springframework.http.MediaType;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/historico/excel")
public class ExcelHistoricoController {

    private final ExcelHistoricoService excelService;
    private final ExcelHistoricoImportacionService importacionService;
    private final ExcelHistoricoValidacionService validacionService;
    private final ExcelHistoricoVerificacionService verificacionService;

    public ExcelHistoricoController(
            ExcelHistoricoService excelService,
            ExcelHistoricoValidacionService validacionService,
            ExcelHistoricoVerificacionService verificacionService,
            ExcelHistoricoImportacionService importacionService) {

        this.excelService = excelService;
        this.validacionService = validacionService;
        this.verificacionService = verificacionService;
        this.importacionService = importacionService;
    }

    // Guarda en la base de datos. Puede crear clientes, por eso exige CLIENTES_CREAR.
    @PreAuthorize("hasAuthority('CERTIFICADOS_EMITIR') and hasAuthority('DIPLOMAS_EMITIR') and hasAuthority('CLIENTES_CREAR')")
    @PostMapping(
        value = "/importar",
        consumes = MediaType.MULTIPART_FORM_DATA_VALUE
    )
    public Map<String, Object> importar(
            @RequestParam("archivo") MultipartFile archivo)
            throws IOException {

        return importacionService.importar(
                excelService.leerExcel(archivo)
        );
    }

    @PreAuthorize("hasAuthority('CERTIFICADOS_EMITIR') and hasAuthority('DIPLOMAS_EMITIR')")
    @PostMapping(
        value = "/revision",
        consumes = MediaType.MULTIPART_FORM_DATA_VALUE
    )
    public Map<String, Object> revision(
            @RequestParam("archivo") MultipartFile archivo)
            throws IOException {

        List<Map<String, Object>> registros =
                verificacionService.verificar(
                        excelService.leerExcel(archivo)
                );

        long validos = registros.stream()
                .filter(r -> "VALIDO".equals(r.get("estado")))
                .count();

        Map<String, Object> respuesta = new java.util.LinkedHashMap<>();

        respuesta.put("total", registros.size());
        respuesta.put("aptos", validos);
        respuesta.put("observados", registros.size() - validos);
        respuesta.put("puedeImportar",
                !registros.isEmpty() && validos == registros.size());
        respuesta.put("registros", registros);

        return respuesta;
    }

    @PreAuthorize("hasAuthority('CERTIFICADOS_EMITIR') and hasAuthority('DIPLOMAS_EMITIR')")
    @PostMapping(
        value = "/preview",
        consumes = MediaType.MULTIPART_FORM_DATA_VALUE
    )
    public List<Map<String, Object>> preview(
            @RequestParam("archivo") MultipartFile archivo)
            throws IOException {

        return excelService.leerExcel(archivo);
    }

    @PreAuthorize("hasAuthority('CERTIFICADOS_EMITIR') and hasAuthority('DIPLOMAS_EMITIR')")
    @PostMapping(
        value = "/validar",
        consumes = MediaType.MULTIPART_FORM_DATA_VALUE
    )
    public List<Map<String, Object>> validar(
            @RequestParam("archivo") MultipartFile archivo)
            throws IOException {

        return validacionService.validar(
                excelService.leerExcel(archivo)
        );
    }

    @PreAuthorize("hasAuthority('CERTIFICADOS_EMITIR') and hasAuthority('DIPLOMAS_EMITIR')")
    @PostMapping(
        value = "/verificar",
        consumes = MediaType.MULTIPART_FORM_DATA_VALUE
    )
    public List<Map<String, Object>> verificar(
            @RequestParam("archivo") MultipartFile archivo)
            throws IOException {

        return verificacionService.verificar(
                excelService.leerExcel(archivo)
        );
    }
}