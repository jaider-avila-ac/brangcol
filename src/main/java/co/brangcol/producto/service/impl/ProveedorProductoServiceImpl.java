package co.brangcol.producto.service.impl;

import java.math.BigDecimal;
import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import co.brangcol.producto.model.DatosProveedorProducto;
import co.brangcol.producto.model.ProveedorProducto;
import co.brangcol.producto.repository.ProveedorProductoRepository;
import co.brangcol.producto.service.ProveedorProductoService;
import co.brangcol.shared.error.NegocioException;
import co.brangcol.shared.permiso.VerificadorPermisos;

@Service
public class ProveedorProductoServiceImpl implements ProveedorProductoService {

	private final ProveedorProductoRepository proveedorProductoRepository;

	private final VerificadorPermisos permisos;

	public ProveedorProductoServiceImpl(ProveedorProductoRepository proveedorProductoRepository,
			VerificadorPermisos permisos) {
		this.proveedorProductoRepository = proveedorProductoRepository;
		this.permisos = permisos;
	}

	@Override
	@Transactional(readOnly = true)
	public List<ProveedorProducto> listar(String item) {
		permisos.exigir("productos:item:consultar");
		return proveedorProductoRepository.listar(item);
	}

	@Override
	@Transactional
	public List<ProveedorProducto> guardar(String item, String tercero, DatosProveedorProducto datos) {
		if (!proveedorProductoRepository.esProveedor(tercero)) {
			throw new NegocioException(HttpStatus.BAD_REQUEST, "Ese tercero no está registrado como proveedor");
		}
		if (datos.ultimoCosto() != null && datos.ultimoCosto().compareTo(BigDecimal.ZERO) < 0) {
			throw new NegocioException(HttpStatus.BAD_REQUEST, "El costo no puede ser negativo");
		}
		if (datos.codigoProveedor() != null && datos.codigoProveedor().length() > 40) {
			throw new NegocioException(HttpStatus.BAD_REQUEST, "El código del proveedor es muy largo (máximo 40)");
		}
		if (proveedorProductoRepository.guardar(item, tercero, datos) == 0) {
			throw new NegocioException(HttpStatus.NOT_FOUND, "Producto no encontrado");
		}
		return proveedorProductoRepository.listar(item);
	}

	@Override
	@Transactional
	public List<ProveedorProducto> quitar(String item, String tercero) {
		proveedorProductoRepository.quitar(item, tercero);
		return proveedorProductoRepository.listar(item);
	}

}
