package co.brangcol.compras.service.impl;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import co.brangcol.compras.model.Compra;
import co.brangcol.compras.model.CompraEncabezado;
import co.brangcol.compras.model.CompraResumen;
import co.brangcol.compras.model.CostoCompra;
import co.brangcol.compras.model.CuentaCompra;
import co.brangcol.compras.model.FiltroCompras;
import co.brangcol.compras.model.Pagina;
import co.brangcol.compras.repository.CompraConsultaRepository;
import co.brangcol.compras.repository.CostoCompraRepository;
import co.brangcol.compras.service.CompraConsultaService;
import co.brangcol.shared.error.NegocioException;
import co.brangcol.shared.permiso.VerificadorPermisos;

@Service
public class CompraConsultaServiceImpl implements CompraConsultaService {

	private static final String CONSULTAR = "compras:compra:consultar";

	private final CompraConsultaRepository consultaRepository;

	private final CostoCompraRepository costoRepository;

	private final VerificadorPermisos permisos;

	public CompraConsultaServiceImpl(CompraConsultaRepository consultaRepository, CostoCompraRepository costoRepository,
			VerificadorPermisos permisos) {
		this.consultaRepository = consultaRepository;
		this.costoRepository = costoRepository;
		this.permisos = permisos;
	}

	@Override
	@Transactional(readOnly = true)
	public Pagina<CompraResumen> listar(FiltroCompras filtro) {
		permisos.exigir(CONSULTAR);
		return consultaRepository.listar(filtro);
	}

	@Override
	@Transactional(readOnly = true)
	public Compra obtener(String codigo) {
		permisos.exigir(CONSULTAR);
		CompraEncabezado encabezado = consultaRepository.encabezado(codigo);
		if (encabezado == null) {
			throw new NegocioException(HttpStatus.NOT_FOUND, "Compra no encontrada");
		}
		List<CuentaCompra> cuentas = consultaRepository.cuentas(codigo);
		return new Compra(encabezado, consultaRepository.lineas(codigo), consultaRepository.pagos(codigo),
				consultaRepository.devoluciones(codigo), cuentas, consultaRepository.recepciones(codigo));
	}

	@Override
	@Transactional(readOnly = true)
	public CostoCompra costo(String item, String proveedor) {
		permisos.exigir(CONSULTAR);
		CostoCompra costo = costoRepository.costo(item, proveedor == null || proveedor.isBlank() ? null : proveedor);
		if (costo == null) {
			throw new NegocioException(HttpStatus.NOT_FOUND, "Producto no encontrado");
		}
		return costo;
	}

}
