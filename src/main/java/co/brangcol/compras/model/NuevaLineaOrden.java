package co.brangcol.compras.model;

import java.math.BigDecimal;

public record NuevaLineaOrden(String item, String presentacion, BigDecimal cantidad, BigDecimal costo) {
}
