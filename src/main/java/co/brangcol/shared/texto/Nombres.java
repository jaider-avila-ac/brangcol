package co.brangcol.shared.texto;

import java.util.regex.Pattern;

import org.springframework.http.HttpStatus;

import co.brangcol.shared.error.NegocioException;

// Nombres y apellidos de personas: solo letras (con tildes), espacios, punto, apostrofe y guion
public final class Nombres {

	private static final Pattern PERSONA = Pattern.compile("^[\\p{L}][\\p{L} .'-]*$");

	private Nombres() {
	}

	public static String validarPersonaOpcional(String nombre, String mensaje) {
		if (nombre != null && !PERSONA.matcher(nombre).matches()) {
			throw new NegocioException(HttpStatus.BAD_REQUEST, mensaje);
		}
		return nombre;
	}

}
