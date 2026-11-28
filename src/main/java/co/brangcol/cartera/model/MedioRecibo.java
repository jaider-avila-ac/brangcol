package co.brangcol.cartera.model;

import java.math.BigDecimal;

public record MedioRecibo(String medio, String cuenta, String referencia, BigDecimal valor) {
}
