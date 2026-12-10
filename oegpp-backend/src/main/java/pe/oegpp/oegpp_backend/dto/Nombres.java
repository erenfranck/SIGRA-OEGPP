package pe.oegpp.oegpp_backend.dto;

import pe.oegpp.oegpp_backend.entity.Cliente;

public final class Nombres {

    private Nombres() {
    }

    // "Nombres ApellidoPaterno ApellidoMaterno", sin espacios sobrantes.
    public static String completo(Cliente c) {
        StringBuilder sb = new StringBuilder();
        agregar(sb, c.getNombres());
        agregar(sb, c.getApellidoPaterno());
        agregar(sb, c.getApellidoMaterno());
        return sb.toString();
    }

    private static void agregar(StringBuilder sb, String parte) {
        if (parte != null && !parte.isBlank()) {
            if (sb.length() > 0) {
                sb.append(' ');
            }
            sb.append(parte.trim());
        }
    }
}