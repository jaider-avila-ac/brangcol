package co.brangcol.shared.texto;

import java.util.Locale;
import java.util.Set;

// Normaliza textos: espacios, mayusculas y minusculas. Las mismas reglas estan en el front (config/normalizar.js).
public final class Textos {

	private static final Locale ES = Locale.of("es", "CO");

	private static final Set<String> CONECTORES = Set.of("de", "del", "la", "las", "los", "y", "e");

	private Textos() {
	}

	public static String vacioANulo(String valor) {
		if (valor == null || valor.isBlank()) {
			return null;
		}
		return valor.trim();
	}

	// Sin espacios al inicio ni al final y uno solo entre palabras (para nombres de una linea)
	public static String espacios(String valor) {
		String limpio = vacioANulo(valor);
		return limpio == null ? null : limpio.replaceAll("\\s+", " ");
	}

	// Quita puntos y espacios que la gente suele escribir en cedulas y NIT (1.045.678.901)
	public static String documento(String valor) {
		String limpio = vacioANulo(valor);
		if (limpio == null) {
			return null;
		}
		return limpio.replace(".", "").replace(" ", "").toUpperCase(ES);
	}

	// Codigos internos (SKU, codigo del proveedor): en mayusculas y sin espacios
	public static String codigo(String valor) {
		String limpio = vacioANulo(valor);
		return limpio == null ? null : limpio.replaceAll("\\s+", "").toUpperCase(ES);
	}

	public static String minusculas(String valor) {
		String limpio = vacioANulo(valor);
		return limpio == null ? null : limpio.toLowerCase(ES);
	}

	// Clientes, proveedores, empresa y direcciones: ANA RUIZ, CALLE 10 # 20-30
	public static String mayusculas(String valor) {
		String limpio = espacios(valor);
		return limpio == null ? null : limpio.toUpperCase(ES);
	}

	// Personas que usan el sistema: Maria de los Angeles Ruiz
	public static String titulo(String valor) {
		String limpio = espacios(valor);
		if (limpio == null) {
			return null;
		}
		String[] palabras = limpio.toLowerCase(ES).split(" ");
		StringBuilder resultado = new StringBuilder();
		for (int i = 0; i < palabras.length; i++) {
			String p = palabras[i];
			if (i > 0) {
				resultado.append(' ');
			}
			resultado.append(i > 0 && CONECTORES.contains(p) ? p : primeraMayuscula(p));
		}
		return resultado.toString();
	}

	// Productos, categorias, marcas, bodegas y cajas: primera letra en mayuscula, sin mayusculas intermedias
	// ("vInIlo" pasa a "vinilo") y respetando las siglas escritas completas (PVC, LED).
	public static String nombreCatalogo(String valor) {
		String limpio = espacios(valor);
		if (limpio == null) {
			return null;
		}
		String[] palabras = limpio.split(" ");
		StringBuilder resultado = new StringBuilder();
		for (int i = 0; i < palabras.length; i++) {
			if (i > 0) {
				resultado.append(' ');
			}
			resultado.append(mezclada(palabras[i]) ? palabras[i].toLowerCase(ES) : palabras[i]);
		}
		return primeraMayuscula(resultado.toString());
	}

	// Tiene minusculas y alguna mayuscula despues de la primera letra
	private static boolean mezclada(String palabra) {
		boolean minuscula = false;
		boolean mayusculaIntermedia = false;
		for (int i = 0; i < palabra.length(); i++) {
			char c = palabra.charAt(i);
			if (Character.isLowerCase(c)) {
				minuscula = true;
			}
			else if (i > 0 && Character.isUpperCase(c)) {
				mayusculaIntermedia = true;
			}
		}
		return minuscula && mayusculaIntermedia;
	}

	private static String primeraMayuscula(String valor) {
		if (valor.isEmpty()) {
			return valor;
		}
		return valor.substring(0, 1).toUpperCase(ES) + valor.substring(1);
	}

}
