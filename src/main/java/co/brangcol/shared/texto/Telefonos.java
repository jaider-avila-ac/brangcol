package co.brangcol.shared.texto;

import java.util.regex.Pattern;

import org.springframework.http.HttpStatus;

import co.brangcol.shared.error.NegocioException;

// Telefonos solo con digitos. En Colombia: celular de 10 digitos (3...) o fijo de 10 digitos (60...).
// Otros paises se escriben con + y el indicativo.
public final class Telefonos {

	private static final Pattern COLOMBIA = Pattern.compile("^(3\\d{9}|60\\d{8})$");

	private static final Pattern INTERNACIONAL = Pattern.compile("^\\+\\d{8,15}$");

	private Telefonos() {
	}

	// Quita espacios, guiones, puntos y parentesis; +57 o 57 delante de un numero colombiano se quita
	public static String normalizar(String valor) {
		String limpio = Textos.vacioANulo(valor);
		if (limpio == null) {
			return null;
		}
		boolean internacional = limpio.startsWith("+");
		String digitos = limpio.replaceAll("\\D", "");
		if (digitos.startsWith("57") && digitos.length() == 12) {
			return digitos.substring(2);
		}
		return internacional ? "+" + digitos : digitos;
	}

	public static String validarOpcional(String telefono) {
		if (telefono != null && !COLOMBIA.matcher(telefono).matches() && !INTERNACIONAL.matcher(telefono).matches()) {
			throw new NegocioException(HttpStatus.BAD_REQUEST,
					"El teléfono no es válido. Escriba los 10 dígitos (celular 3..., fijo 60...) o +indicativo si es de otro país");
		}
		return telefono;
	}

}
