package co.brangcol.tesoreria.model;

import java.math.BigDecimal;
import java.time.LocalDate;

public record NuevoGasto(String concepto, BigDecimal valor, String cuenta, String medio, String proveedor, String descripcion, LocalDate fecha, String referencia) {
}
