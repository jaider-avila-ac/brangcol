package co.brangcol.ventas.dto;

import java.time.OffsetDateTime;

public record RevisionCotizacionResponse(int revision, OffsetDateTime creadaEn, Object datos) {
}
