package co.brangcol.shared.numero;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.math.BigDecimal;

import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;

import co.brangcol.shared.error.NegocioException;

class NumerosTest {

	@Test
	void mayorQueCeroRechazaCeroNegativoYVacio() {
		assertEquals(new BigDecimal("5"), Numeros.mayorQueCero(new BigDecimal("5"), "x"));
		assertThrows(NegocioException.class, () -> Numeros.mayorQueCero(BigDecimal.ZERO, "x"));
		assertThrows(NegocioException.class, () -> Numeros.mayorQueCero(new BigDecimal("-1"), "x"));
		NegocioException error = assertThrows(NegocioException.class, () -> Numeros.mayorQueCero(null, "Escriba el valor"));
		assertEquals(HttpStatus.BAD_REQUEST, error.getEstado());
		assertEquals("Escriba el valor", error.getMessage());
	}

	@Test
	void ceroOMasAceptaCero() {
		assertEquals(BigDecimal.ZERO, Numeros.ceroOMas(BigDecimal.ZERO, "x"));
		assertThrows(NegocioException.class, () -> Numeros.ceroOMas(new BigDecimal("-0.01"), "x"));
		assertThrows(NegocioException.class, () -> Numeros.ceroOMas(null, "x"));
	}

	@Test
	void opcionalesAceptanVacio() {
		assertNull(Numeros.ceroOMasOpcional(null, "x"));
		assertNull(Numeros.mayorQueCeroOpcional(null, "x"));
		assertNull(Numeros.porcentajeOpcional(null, "x"));
		assertThrows(NegocioException.class, () -> Numeros.mayorQueCeroOpcional(BigDecimal.ZERO, "x"));
		assertThrows(NegocioException.class, () -> Numeros.ceroOMasOpcional(new BigDecimal("-3"), "x"));
	}

	@Test
	void porcentajeDeCeroACien() {
		assertEquals(Numeros.CIEN, Numeros.porcentajeOpcional(Numeros.CIEN, "x"));
		assertThrows(NegocioException.class, () -> Numeros.porcentajeOpcional(new BigDecimal("100.01"), "x"));
		assertThrows(NegocioException.class, () -> Numeros.porcentajeOpcional(new BigDecimal("-1"), "x"));
	}

	@Test
	void redondearDineroADosDecimales() {
		assertEquals(new BigDecimal("1234.57"), Numeros.redondearDinero(new BigDecimal("1234.565")));
		assertEquals(new BigDecimal("10.00"), Numeros.redondearDinero(BigDecimal.TEN));
		assertNull(Numeros.redondearDinero(null));
	}

}
