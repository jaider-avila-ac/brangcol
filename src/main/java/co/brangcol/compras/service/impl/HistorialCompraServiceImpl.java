package co.brangcol.compras.service.impl;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import co.brangcol.compras.model.CompraDeProducto;
import co.brangcol.compras.repository.HistorialCompraRepository;
import co.brangcol.compras.service.HistorialCompraService;
import co.brangcol.shared.permiso.VerificadorPermisos;

@Service
public class HistorialCompraServiceImpl implements HistorialCompraService {

	private final HistorialCompraRepository historialRepository;

	private final VerificadorPermisos permisos;

	public HistorialCompraServiceImpl(HistorialCompraRepository historialRepository, VerificadorPermisos permisos) {
		this.historialRepository = historialRepository;
		this.permisos = permisos;
	}

	@Override
	@Transactional(readOnly = true)
	public List<CompraDeProducto> deProducto(String item) {
		permisos.exigir("compras:compra:consultar");
		return historialRepository.deProducto(item);
	}

}
