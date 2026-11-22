package co.brangcol.ventas.service.impl;

import org.springframework.http.HttpStatus;

import co.brangcol.shared.error.NegocioException;

// Motivo de una anulacion: obligatorio y corto
final class Motivo {

	private static final int MAXIMO = 300;

	private Motivo() {
	}

	static String limpio(String motivo) {
		if (motivo == null || motivo.isBlank()) {
			throw new NegocioException(HttpStatus.BAD_REQUEST, "Escriba el motivo de la anulación");
		}
		String limpio = motivo.trim();
		if (limpio.length() > MAXIMO) {
			throw new NegocioException(HttpStatus.BAD_REQUEST, "El motivo es muy largo");
		}
		return limpio;
	}

}
