package co.brangcol.ventas.model;

import java.util.List;

// Estado del material de una linea: DESCONTADO, PENDIENTE, SIN_MATERIAL o NO_APLICA
public record MaterialVenta(int orden, String estado, List<MaterialSalida> materiales) {
}
