package co.brangcol.producto.service.impl;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import co.brangcol.producto.model.DatosItem;
import co.brangcol.producto.model.ExistenciaInicial;
import co.brangcol.producto.model.Item;
import co.brangcol.producto.service.AltaProductoService;
import co.brangcol.producto.service.ExistenciaInicialService;
import co.brangcol.producto.service.ItemService;
import co.brangcol.shared.error.NegocioException;

// Crear un producto y, si ya tiene unidades, su inventario inicial: todo o nada
@Service
public class AltaProductoServiceImpl implements AltaProductoService {

	private final ItemService itemService;

	private final ExistenciaInicialService existenciaInicialService;

	public AltaProductoServiceImpl(ItemService itemService, ExistenciaInicialService existenciaInicialService) {
		this.itemService = itemService;
		this.existenciaInicialService = existenciaInicialService;
	}

	@Override
	@Transactional
	public Item crear(DatosItem datos, ExistenciaInicial inicial) {
		Item item = itemService.crear(datos);
		if (inicial == null) {
			return item;
		}
		if (!item.manejaInventario()) {
			throw new NegocioException(HttpStatus.BAD_REQUEST, "Este producto no controla existencias: no lleva cantidad inicial");
		}
		existenciaInicialService.registrar(item.codigo(), inicial);
		return itemService.obtener(item.codigo());
	}

}
