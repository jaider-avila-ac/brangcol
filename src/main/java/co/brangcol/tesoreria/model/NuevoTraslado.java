package co.brangcol.tesoreria.model;

import java.math.BigDecimal;
import java.time.LocalDate;

public record NuevoTraslado(String origen, String destino, BigDecimal valor, String medio, String descripcion, LocalDate fecha) {
}
