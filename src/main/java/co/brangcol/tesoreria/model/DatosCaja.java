package co.brangcol.tesoreria.model;

import java.math.BigDecimal;

public record DatosCaja(String tipo, String nombre, Boolean activa, String banco, String numeroCuenta, String tipoCuenta,
		BigDecimal montoFondo) {
}
