package co.brangcol.tesoreria.dto;

import java.math.BigDecimal;
import java.time.LocalDate;

public record TrasladoRequest(String origen, String destino, BigDecimal valor, String medio, String descripcion, LocalDate fecha) {
}
