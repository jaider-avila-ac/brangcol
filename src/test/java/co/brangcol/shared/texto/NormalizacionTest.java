package co.brangcol.shared.texto;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.Test;

import co.brangcol.shared.error.NegocioException;

class NormalizacionTest {

	@Test
	void mayusculasParaClientesYDirecciones() {
		assertEquals("ANA RUIZ PÉREZ", Textos.mayusculas("  ana   ruiz pérez "));
		assertEquals("CALLE 10 # 20-30", Textos.mayusculas("calle 10 # 20-30"));
		assertNull(Textos.mayusculas("   "));
	}

	@Test
	void tituloParaUsuarios() {
		assertEquals("María de los Ángeles Ruiz", Textos.titulo("MARÍA DE LOS ÁNGELES ruiz"));
		assertEquals("De la Hoz", Textos.titulo("de la hoz"));
	}

	@Test
	void catalogoSinMayusculasIntermediasYConSiglas() {
		assertEquals("Vinilo blanco", Textos.nombreCatalogo("vInIlo blanco"));
		assertEquals("Cinta LED blanca", Textos.nombreCatalogo("cinta LED blanca"));
		assertEquals("Tubo PVC 3 pulgadas", Textos.nombreCatalogo("tubo PVC   3 pulgadas"));
		assertEquals("Camisa Polo", Textos.nombreCatalogo("camisa Polo"));
	}

	@Test
	void codigosEnMayusculasSinEspacios() {
		assertEquals("ACR-3MM", Textos.codigo(" acr-3 mm "));
	}

	@Test
	void correosEnMinusculasYConDominio() {
		assertEquals("ana.ruiz@empresa.com.co", Correos.normalizar(" Ana.Ruiz@Empresa.COM.co "));
		assertEquals("ana@empresa.com", Correos.validar("ana@empresa.com"));
		assertThrows(NegocioException.class, () -> Correos.validar("ana@empresa"));
		assertThrows(NegocioException.class, () -> Correos.validar("ana.empresa.com"));
		assertThrows(NegocioException.class, () -> Correos.validar(null));
		assertNull(Correos.validarOpcional(null));
	}

	@Test
	void telefonosSoloDigitos() {
		assertEquals("3001234567", Telefonos.normalizar("300 123 4567"));
		assertEquals("3001234567", Telefonos.normalizar("+57 300-123-4567"));
		assertEquals("6053334455", Telefonos.normalizar("(605) 333 4455"));
		assertEquals("+13055551234", Telefonos.normalizar("+1 305 555 1234"));
		assertEquals("3001234567", Telefonos.validarOpcional("3001234567"));
		assertEquals("6053334455", Telefonos.validarOpcional("6053334455"));
		assertThrows(NegocioException.class, () -> Telefonos.validarOpcional("12345"));
		assertThrows(NegocioException.class, () -> Telefonos.validarOpcional("4001234567"));
	}

	@Test
	void nombresDePersonaSoloLetras() {
		assertEquals("José O'Neil", Nombres.validarPersonaOpcional("José O'Neil", "x"));
		assertThrows(NegocioException.class, () -> Nombres.validarPersonaOpcional("Ana123", "x"));
	}

}
