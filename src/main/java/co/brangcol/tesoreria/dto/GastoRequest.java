package co.brangcol.tesoreria.dto;

import java.math.BigDecimal;
import java.time.LocalDate;

public record GastoRequest(String concepto, BigDecimal valor, String cuenta, String medio, String proveedor, String descripcion, LocalDate fecha, String referencia) {
}
