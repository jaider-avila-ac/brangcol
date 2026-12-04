package co.brangcol.ventas.model;

import java.math.BigDecimal;

// Material que salio por una linea de venta: por la venta (receta o material de la linea) o anotado despues
public record MaterialSalida(String material, BigDecimal cantidad, String unidad, String origen) {
}
