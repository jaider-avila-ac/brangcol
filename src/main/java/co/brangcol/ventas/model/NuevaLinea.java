package co.brangcol.ventas.model;

import java.math.BigDecimal;
import java.util.List;

public record NuevaLinea(String item, String presentacion, BigDecimal cantidad, BigDecimal precio, BigDecimal descuento, String descripcion, String impuesto, Integer cotizacionLinea, BigDecimal ancho, BigDecimal alto, String acabado, List<MaterialUsado> materiales) {
}
