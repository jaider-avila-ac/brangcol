package co.brangcol.compras.service.impl;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import co.brangcol.compras.model.FiltroOrdenes;
import co.brangcol.compras.model.Orden;
import co.brangcol.compras.model.OrdenEncabezado;
import co.brangcol.compras.model.OrdenResumen;
import co.brangcol.compras.model.Pagina;
import co.brangcol.compras.repository.CompraConsultaRepository;
import co.brangcol.compras.repository.OrdenCompraConsultaRepository;
import co.brangcol.compras.service.OrdenCompraConsultaService;
import co.brangcol.shared.error.NegocioException;
import co.brangcol.shared.permiso.VerificadorPermisos;

@Service
public class OrdenCompraConsultaServiceImpl implements OrdenCompraConsultaService {

	private final OrdenCompraConsultaRepository consultaRepository;

	private final CompraConsultaRepository compraConsultaRepository;

	private final VerificadorPermisos permisos;

	public OrdenCompraConsultaServiceImpl(OrdenCompraConsultaRepository consultaRepository,
			CompraConsultaRepository compraConsultaRepository, VerificadorPermisos permisos) {
		this.consultaRepository = consultaRepository;
		this.compraConsultaRepository = compraConsultaRepository;
		this.permisos = permisos;
	}

	@Override
	@Transactional(readOnly = true)
	public Pagina<OrdenResumen> listar(FiltroOrdenes filtro) {
		permisos.exigir("compras:compra:consultar");
		return consultaRepository.listar(filtro);
	}

	@Override
	@Transactional(readOnly = true)
	public Orden obtener(String codigo) {
		permisos.exigir("compras:compra:consultar");
		OrdenEncabezado encabezado = consultaRepository.encabezado(codigo);
		if (encabezado == null) {
			throw new NegocioException(HttpStatus.NOT_FOUND, "Orden de compra no encontrada");
		}
		return new Orden(encabezado, consultaRepository.lineas(codigo), compraConsultaRepository.deOrden(codigo));
	}

}
