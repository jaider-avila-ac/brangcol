package co.brangcol.producto.service;

import co.brangcol.producto.model.DatosItem;
import co.brangcol.producto.model.ExistenciaInicial;
import co.brangcol.producto.model.Item;

public interface AltaProductoService {

	Item crear(DatosItem datos, ExistenciaInicial inicial);

}
