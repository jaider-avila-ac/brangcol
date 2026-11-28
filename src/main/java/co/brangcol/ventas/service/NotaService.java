package co.brangcol.ventas.service;

import co.brangcol.ventas.model.NuevaNota;
import co.brangcol.ventas.model.Venta;

public interface NotaService {

	Venta registrar(String factura, NuevaNota nota);

}
