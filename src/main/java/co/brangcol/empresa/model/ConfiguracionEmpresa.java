package co.brangcol.empresa.model;

import java.math.BigDecimal;

public record ConfiguracionEmpresa(int decimalesCantidad, int decimalesPrecio, boolean controlaInventario,
		boolean permiteInventarioNegativo, int maxSesionesPorUsuario, int minutosInactividad,
		String aplicacionPagos, BigDecimal rebajaMaxima) {
}
