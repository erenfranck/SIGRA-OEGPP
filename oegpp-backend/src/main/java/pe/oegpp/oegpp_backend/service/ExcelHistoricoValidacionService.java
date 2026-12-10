package pe.oegpp.oegpp_backend.service;

import org.springframework.stereotype.Service;
import java.util.*;

@Service
public class ExcelHistoricoValidacionService {

    public List<Map<String, Object>> validar(
            List<Map<String, Object>> filas) {

        List<Map<String, Object>> resultado = new ArrayList<>();
        Set<String> registros = new HashSet<>();

        for (Map<String, Object> fila : filas) {

            @SuppressWarnings("unchecked")
            List<String> datos = (List<String>) fila.get("datos");

            if (datos == null || datos.isEmpty()) continue;

// Ignorar filas sin informacion documental real.
// Las columnas 0 a 6 contienen los datos principales.
boolean filaVacia = true;

for (int i = 0; i < Math.min(7, datos.size()); i++) {
    String celda = datos.get(i);

    if (celda != null && !celda.trim().isEmpty()) {
        filaVacia = false;
        break;
    }
}

if (filaVacia) continue;

            String tipo = valor(datos, 0);

            if (tipo.equalsIgnoreCase("TIPO REGISTRO")) continue;

            List<String> observaciones = new ArrayList<>();

            String codigo = valor(datos, 1);
            String nombre = valor(datos, 2);
            String dni = valor(datos, 3);
            String curso = valor(datos, 4);
            String numero = valor(datos, 5);
            String libro = valor(datos, 6);
            String revision = valor(datos, 13);
            String origenNotas = valor(datos, 25);

            String folio = valor(datos, 7);
            String fechaEmision = valor(datos, 11);
            String horas = valor(datos, 12);

            if (!folio.isBlank()) {
                if (!folio.matches("[0-9]+")) {
                    observaciones.add("El folio debe ser numerico");
                } else {
                    try {
                        if (Integer.parseInt(folio) <= 0) {
                            observaciones.add("El folio debe ser mayor a cero");
                        }
                    } catch (NumberFormatException e) {
                        observaciones.add("El folio excede el valor permitido");
                    }
                }
            }

            if (tipo.equalsIgnoreCase("DIPLOMA")
                    && fechaEmision.isBlank()) {
                observaciones.add("Falta fecha de emision del diploma");
            }

            if (!fechaEmision.isBlank()) {
                try {
                    java.time.LocalDate fecha =
                            java.time.LocalDate.parse(fechaEmision);

                    if (fecha.isAfter(java.time.LocalDate.now())) {
                        observaciones.add("La fecha de emision es futura");
                    }
                } catch (java.time.format.DateTimeParseException e) {
                    observaciones.add("Fecha de emision invalida: usar AAAA-MM-DD");
                }
            }

            if (!horas.isBlank()) {
                try {
                    if (Integer.parseInt(horas) <= 0) {
                        observaciones.add("Las horas deben ser mayores a cero");
                    }
                } catch (NumberFormatException e) {
                    observaciones.add("Las horas deben ser un numero entero valido");
                }
            }

            if (!tipo.equalsIgnoreCase("DIPLOMA")
                    && !tipo.equalsIgnoreCase("CERTIFICADO")) {
                observaciones.add("Tipo de registro no reconocido");
            }

            if (codigo.isBlank())
                observaciones.add("Falta codigo de documento");

            if (nombre.isBlank())
                observaciones.add("Falta nombre");

            if (dni.isBlank())
                observaciones.add("Falta DNI");
            else if (!dni.matches("[0-9]{8}"))
                observaciones.add("DNI debe tener 8 digitos");

            if (curso.isBlank())
                observaciones.add("Falta curso o diplomado");

            if (numero.isBlank())
                observaciones.add("Falta numero de registro");

            if (libro.isBlank())
                observaciones.add("Falta libro");

            String clave = libro + "|" + numero + "|" + tipo;

            if (!numero.isBlank() && !libro.isBlank()
                    && !registros.add(clave.toUpperCase(Locale.ROOT))) {
                observaciones.add("Posible registro duplicado en Excel");
            }

            if (!revision.equalsIgnoreCase("VERIFICADO"))
                observaciones.add("Pendiente de verificacion documental");

            if (origenNotas.toUpperCase(Locale.ROOT).contains("SIMULADAS"))
                observaciones.add("Notas simuladas: no importar como oficiales");

            Map<String, Object> item = new LinkedHashMap<>();
            item.put("hoja", fila.get("hoja"));
            item.put("fila", fila.get("fila"));
            item.put("tipo", tipo);
            item.put("codigo", codigo);
            item.put("dni", dni);
            item.put("curso", curso);
            item.put("numeroRegistro", numero);
            item.put("estado", observaciones.isEmpty()
                    ? "VALIDO" : "OBSERVADO");
            item.put("observaciones", observaciones);

            resultado.add(item);
        }

        return resultado;
    }

    private String valor(List<String> datos, int indice) {
        if (indice >= datos.size()) return "";
        String valor = datos.get(indice);
        return valor == null ? "" : valor.trim();
    }
}