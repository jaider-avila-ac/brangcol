package co.brangcol.ventas.dto;

import java.math.BigDecimal;
import java.util.List;

public record LineaRequest(String item, String presentacion, BigDecimal cantidad, BigDecimal precio, BigDecimal descuento, String descripcion, String impuesto, Integer cotizacionLinea, BigDecimal ancho, BigDecimal alto, String acabado, List<MaterialUsadoRequest> materiales) {
}
