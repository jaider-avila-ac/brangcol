package co.brangcol.cartera.model;

import java.math.BigDecimal;

public record NuevoMedio(String medio, String cuenta, BigDecimal valor, String referencia) {
}
