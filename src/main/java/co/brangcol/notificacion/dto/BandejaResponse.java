package co.brangcol.notificacion.dto;

import java.util.List;

public record BandejaResponse(long noLeidas, List<NotificacionResponse> notificaciones) {
}
