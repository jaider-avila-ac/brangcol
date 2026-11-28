package co.brangcol.compras.dto;

import java.time.LocalDate;

public record RecepcionCompraResponse(String codigo, String numero, LocalDate fecha, String bodega, String estado, String motivoAnulacion, String recibidoPor, String detalle) {
}
