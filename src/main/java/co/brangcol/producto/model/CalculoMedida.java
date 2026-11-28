package co.brangcol.producto.model;

import java.math.BigDecimal;

public record CalculoMedida(String item, BigDecimal ancho, BigDecimal alto, String acabado, BigDecimal valorCm2) {
}
