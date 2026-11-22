package co.brangcol.inventario.dto;

import java.math.BigDecimal;

// presentacion: codigo de la unidad en que se escribio la cantidad (ej. RM = resma); vacio = unidad base
public record LineaRequest(String item, String sentido, BigDecimal cantidad, BigDecimal costo, String presentacion) {
}
