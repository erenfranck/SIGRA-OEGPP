
package pe.oegpp.oegpp_backend.service;

import org.apache.poi.ss.usermodel.*;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

@Service
public class HistoricoExcelService {

    public List<String> leerExcel(MultipartFile archivo) throws IOException {

        List<String> resultados = new ArrayList<>();

        try (Workbook workbook = WorkbookFactory.create(archivo.getInputStream())) {

            Sheet hoja = workbook.getSheetAt(0);
            DataFormatter formatter = new DataFormatter();

            for (int i = 1; i <= hoja.getLastRowNum(); i++) {

                Row fila = hoja.getRow(i);
                if (fila == null) {
                    continue;
                }

                Cell celda = fila.getCell(0);

                String valor = celda == null
                        ? ""
                        : formatter.formatCellValue(celda);

                resultados.add(
                        "Fila " + (i + 1) + ": " + valor
                );
            }
        }

        return resultados;
    }
}
