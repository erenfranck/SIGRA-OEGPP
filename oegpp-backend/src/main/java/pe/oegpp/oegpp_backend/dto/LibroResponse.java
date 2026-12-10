package pe.oegpp.oegpp_backend.dto;

import pe.oegpp.oegpp_backend.entity.Libro;

public record LibroResponse(
        Long idLibro,
        String tipo,
        Integer numero,
        String nombre,
        String estado) {

    public static LibroResponse de(Libro l) {
        return new LibroResponse(l.getIdLibro(), l.getTipo(), l.getNumero(), l.getNombre(), l.getEstado());
    }
}