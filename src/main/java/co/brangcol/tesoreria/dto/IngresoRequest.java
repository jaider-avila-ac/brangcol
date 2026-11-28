package co.brangcol.tesoreria.dto;

import java.math.BigDecimal;
import java.time.LocalDate;

public record IngresoRequest(String concepto, BigDecimal valor, String cuenta, String medio, String tercero, String descripcion, LocalDate fecha, String referencia) {
}
