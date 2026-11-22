package co.brangcol.notificacion.dto;

import java.time.OffsetDateTime;

public record NotificacionResponse(String codigo, String tipo, String titulo, String mensaje, String enlace, boolean leida, OffsetDateTime creadaEn) {
}
