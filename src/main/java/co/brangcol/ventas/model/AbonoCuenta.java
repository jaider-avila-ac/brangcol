package co.brangcol.ventas.model;

import java.math.BigDecimal;
import java.time.LocalDate;

public record AbonoCuenta(String codigo, String numero, LocalDate fecha, String medios, BigDecimal valor, String estado, BigDecimal saldoAntes, BigDecimal saldoDespues) {
}
