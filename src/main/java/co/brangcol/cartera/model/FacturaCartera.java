package co.brangcol.cartera.model;

import java.math.BigDecimal;
import java.time.LocalDate;

public record FacturaCartera(String codigo, String numero, String clase, LocalDate fecha, LocalDate vencimiento, BigDecimal total, BigDecimal pagado, BigDecimal saldo, String estado, int diasVencida) {
}
