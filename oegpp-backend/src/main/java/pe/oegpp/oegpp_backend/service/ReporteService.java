
package pe.oegpp.oegpp_backend.service;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeSet;

@Service
public class ReporteService {

    private final JdbcTemplate jdbc;

    public ReporteService(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    public Map<String, Object> resumen() {
        Map<String, Object> resultado = new LinkedHashMap<>();

        resultado.put("clientes",
            contar("SELECT COUNT(*) FROM clientes"));

        resultado.put("matriculas",
            contar("SELECT COUNT(*) FROM matriculas"));

        resultado.put("certificados",
            contar("SELECT COUNT(*) FROM certificados WHERE estado = 'EMITIDO'"));

        resultado.put("diplomas",
            contar("SELECT COUNT(*) FROM diplomas WHERE estado = 'EMITIDO'"));

        resultado.put("modulosCulminados",
            contar("SELECT COUNT(*) FROM matricula_modulo WHERE estado = 'CULMINADO'"));

        return resultado;
    }

    private Long contar(String sql) {
        return jdbc.queryForObject(sql, Long.class);
    }

    public List<Integer> anios() {
        TreeSet<Integer> anios = new TreeSet<>();

        anios.add(LocalDate.now().getYear());

        String sql = """
            SELECT DISTINCT EXTRACT(YEAR FROM fecha)::int AS anio
            FROM (
                SELECT fecha_matricula AS fecha FROM matriculas
                UNION ALL
                SELECT fecha_emision FROM certificados
                UNION ALL
                SELECT fecha_emision FROM diplomas
                UNION ALL
                SELECT fecha_culminacion FROM matricula_modulo
                WHERE fecha_culminacion IS NOT NULL
            ) fechas
            WHERE fecha IS NOT NULL
            """;

        jdbc.query(sql, rs -> {
            anios.add(rs.getInt("anio"));
        });

        return new ArrayList<>(anios.descendingSet());
    }

    public List<Map<String, Object>> matriculasPorMes(int anio) {
        return agruparPorMes(
            "matriculas", "fecha_matricula", anio
        );
    }

    public List<Map<String, Object>> certificadosPorMes(int anio) {
        return agruparPorMes(
            "certificados", "fecha_emision", anio
        );
    }

    public List<Map<String, Object>> diplomasPorMes(int anio) {
        return agruparPorMes(
            "diplomas", "fecha_emision", anio
        );
    }

    public List<Map<String, Object>> culminacionesPorMes(int anio) {
        return agruparPorMes(
            "matricula_modulo", "fecha_culminacion", anio
        );
    }

    private List<Map<String, Object>> agruparPorMes(
        String tabla,
        String columna,
        int anio
    ) {
        String sql = """
            SELECT EXTRACT(MONTH FROM %s)::int AS mes,
                   COUNT(*) AS total
            FROM %s
            WHERE %s >= ? AND %s < ?
            GROUP BY EXTRACT(MONTH FROM %s)
            ORDER BY mes
            """.formatted(
                columna, tabla, columna, columna, columna
            );

        LocalDate inicio = LocalDate.of(anio, 1, 1);
        LocalDate fin = inicio.plusYears(1);

        Map<Integer, Long> cantidades = new LinkedHashMap<>();

        jdbc.query(sql, rs -> {
            cantidades.put(
                rs.getInt("mes"),
                rs.getLong("total")
            );
        }, inicio, fin);

        String[] meses = {
            "Enero", "Febrero", "Marzo", "Abril",
            "Mayo", "Junio", "Julio", "Agosto",
            "Septiembre", "Octubre", "Noviembre",
            "Diciembre"
        };

        List<Map<String, Object>> resultado = new ArrayList<>();

        for (int mes = 1; mes <= 12; mes++) {
            Map<String, Object> fila = new LinkedHashMap<>();

            fila.put("mes", mes);
            fila.put("nombreMes", meses[mes - 1]);
            fila.put("total", cantidades.getOrDefault(mes, 0L));

            resultado.add(fila);
        }

        return resultado;
    }
}
