package co.brangcol.ventas.model;

import java.util.List;

public record NuevaNota(String tipo, Integer concepto, String motivo, boolean devuelveInventario, List<NuevaLineaNota> lineas) {
}
