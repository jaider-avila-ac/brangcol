package co.brangcol.tesoreria.dto;

import java.time.OffsetDateTime;

public record CajaTurnoResponse(String caja, String nombre, String turno, String cajero, OffsetDateTime abiertoEn,
		boolean esMio) {
}
