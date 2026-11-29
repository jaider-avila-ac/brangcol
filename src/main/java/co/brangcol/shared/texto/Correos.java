package co.brangcol.shared.texto;

import java.util.regex.Pattern;

import org.springframework.http.HttpStatus;

import co.brangcol.shared.error.NegocioException;

// Correos en minusculas, sin espacios, con @ y un dominio terminado en letras (.com, .co, .com.co)
public final class Correos {

	private static final Pattern FORMATO = Pattern.compile("^[a-z0-9._%+-]+@[a-z0-9-]+(\\.[a-z0-9-]+)*\\.[a-z]{2,}$");

	private static final int MAXIMO = 254;

	private Correos() {
	}

	public static String normalizar(String valor) {
		String limpio = Textos.minusculas(valor);
		return limpio == null ? null : limpio.replaceAll("\\s+", "");
	}

	// Vacio se acepta; si viene, debe ser un correo
	public static String validarOpcional(String correo) {
		if (correo != null && (correo.length() > MAXIMO || !FORMATO.matcher(correo).matches())) {
			throw new NegocioException(HttpStatus.BAD_REQUEST, "El correo no es válido. Ej. nombre@empresa.com");
		}
		return correo;
	}

	public static String validar(String correo) {
		if (correo == null) {
			throw new NegocioException(HttpStatus.BAD_REQUEST, "Escriba el correo");
		}
		return validarOpcional(correo);
	}

}
