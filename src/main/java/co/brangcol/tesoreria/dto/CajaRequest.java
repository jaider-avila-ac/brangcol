package co.brangcol.tesoreria.dto;

import java.math.BigDecimal;

public record CajaRequest(String tipo, String nombre, Boolean activa, String banco, String numeroCuenta,
		String tipoCuenta, BigDecimal montoFondo) {
}
