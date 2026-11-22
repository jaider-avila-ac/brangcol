package co.brangcol.producto.mapper;

import java.util.ArrayList;
import java.util.List;

import org.springframework.stereotype.Component;

import co.brangcol.producto.dto.ProveedorProductoRequest;
import co.brangcol.producto.dto.ProveedorProductoResponse;
import co.brangcol.producto.model.DatosProveedorProducto;
import co.brangcol.producto.model.ProveedorProducto;
import co.brangcol.shared.texto.Textos;

@Component
public class ProveedorProductoMapper {

	public DatosProveedorProducto aDatos(ProveedorProductoRequest request) {
		if (request == null) {
			return new DatosProveedorProducto(null, null);
		}
		return new DatosProveedorProducto(Textos.vacioANulo(request.codigoProveedor()), request.ultimoCosto());
	}

	public List<ProveedorProductoResponse> aRespuestas(List<ProveedorProducto> proveedores) {
		List<ProveedorProductoResponse> respuestas = new ArrayList<>();
		for (ProveedorProducto p : proveedores) {
			respuestas.add(new ProveedorProductoResponse(p.tercero(), p.nombre(), p.documento(), p.codigoProveedor(),
					p.ultimoCosto(), p.fechaUltimoCosto()));
		}
		return respuestas;
	}

}
