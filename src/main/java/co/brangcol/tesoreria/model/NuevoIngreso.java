package co.brangcol.tesoreria.model;

import java.math.BigDecimal;
import java.time.LocalDate;

public record NuevoIngreso(String concepto, BigDecimal valor, String cuenta, String medio, String tercero, String descripcion, LocalDate fecha, String referencia) {
}
