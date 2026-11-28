package co.brangcol.ventas.model;

import java.math.BigDecimal;

public record MaterialLinea(String item, String nombre, BigDecimal cantidad, String unidad, String origen) {
}
