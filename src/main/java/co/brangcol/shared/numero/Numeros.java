package co.brangcol.shared.numero;

import java.math.BigDecimal;
import java.math.RoundingMode;

import org.springframework.http.HttpStatus;

import co.brangcol.shared.error.NegocioException;

// Validaciones de dinero y cantidades en un solo lugar. Devuelven el valor para usarlo en la misma linea
// y responden 400 con el mensaje dado si no cumple.
public final class Numeros {

	public static final BigDecimal CIEN = new BigDecimal("100");

	private Numeros() {
	}

	// Obligatorio y mayor que cero: cantidades, pagos, anchos
	public static BigDecimal mayorQueCero(BigDecimal valor, String mensaje) {
		if (valor == null || valor.signum() <= 0) {
			fallar(mensaje);
		}
		return valor;
	}

	// Obligatorio y puede ser cero: precios, abonos
	public static BigDecimal ceroOMas(BigDecimal valor, String mensaje) {
		if (valor == null || valor.signum() < 0) {
			fallar(mensaje);
		}
		return valor;
	}

	// Opcional; si viene, mayor que cero
	public static BigDecimal mayorQueCeroOpcional(BigDecimal valor, String mensaje) {
		if (valor != null && valor.signum() <= 0) {
			fallar(mensaje);
		}
		return valor;
	}

	// Opcional; si viene, cero o mas: costos, cupo de credito, minimos
	public static BigDecimal ceroOMasOpcional(BigDecimal valor, String mensaje) {
		if (valor != null && valor.signum() < 0) {
			fallar(mensaje);
		}
		return valor;
	}

	// Opcional; si viene, de 0 a 100: descuentos y merma
	public static BigDecimal porcentajeOpcional(BigDecimal valor, String mensaje) {
		if (valor != null && (valor.signum() < 0 || valor.compareTo(CIEN) > 0)) {
			fallar(mensaje);
		}
		return valor;
	}

	// Dinero a dos decimales, redondeando a la mitad hacia arriba
	public static BigDecimal redondearDinero(BigDecimal valor) {
		return valor == null ? null : valor.setScale(2, RoundingMode.HALF_UP);
	}

	private static void fallar(String mensaje) {
		throw new NegocioException(HttpStatus.BAD_REQUEST, mensaje);
	}

}
