package pe.oegpp.oegpp_backend.service;

import org.apache.poi.ss.usermodel.*;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Service
public class ExcelHistoricoService {

    public List<Map<String, Object>> leerExcel(MultipartFile archivo)
            throws IOException {

        if (archivo == null || archivo.isEmpty()) {
            throw new IllegalArgumentException("El archivo Excel esta vacio");
        }

        List<Map<String, Object>> resultado = new ArrayList<>();

        try (Workbook workbook = WorkbookFactory.create(archivo.getInputStream())) {

            DataFormatter formatter = new DataFormatter();

            for (int i = 0; i < workbook.getNumberOfSheets(); i++) {

                Sheet hoja = workbook.getSheetAt(i);

                for (Row fila : hoja) {

                    Map<String, Object> registro = new LinkedHashMap<>();

                    registro.put("hoja", hoja.getSheetName());
                    registro.put("fila", fila.getRowNum() + 1);

                    List<String> celdas = new ArrayList<>();

                    int totalCeldas = Math.max(0, fila.getLastCellNum());

                    for (int j = 0; j < totalCeldas; j++) {

                        Cell celda = fila.getCell(j);

                        String valor = celda == null
                                ? ""
                                : formatter.formatCellValue(celda);

                        celdas.add(valor);
                    }

                    // Conservar encabezados y filas con datos documentales.
                    // Ignorar filas que solo contienen formulas de notas.
                    boolean tieneDatos = false;

                    for (int k = 0; k < Math.min(7, celdas.size()); k++) {
                        String valorCelda = celdas.get(k);

                        if (valorCelda != null
                                && !valorCelda.trim().isEmpty()) {
                            tieneDatos = true;
                            break;
                        }
                    }

                    if (!tieneDatos) {
                        continue;
                    }

                    registro.put("datos", celdas);
                    resultado.add(registro);
                }
            }
        }

        return resultado;
    }
}