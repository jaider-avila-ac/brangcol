package co.brangcol.ventas.service.impl;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import co.brangcol.shared.error.NegocioException;
import co.brangcol.shared.permiso.VerificadorPermisos;
import co.brangcol.ventas.model.Cotizacion;
import co.brangcol.ventas.model.CotizacionEncabezado;
import co.brangcol.ventas.model.CotizacionResumen;
import co.brangcol.ventas.model.FiltroCotizaciones;
import co.brangcol.ventas.model.Pagina;
import co.brangcol.ventas.repository.CotizacionConsultaRepository;
import co.brangcol.ventas.service.CotizacionConsultaService;
import co.brangcol.ventas.service.VentaConsultaService;

@Service
public class CotizacionConsultaServiceImpl implements CotizacionConsultaService {

	private final CotizacionConsultaRepository consultaRepository;

	private final VentaConsultaService ventaConsultaService;

	private final VerificadorPermisos permisos;

	public CotizacionConsultaServiceImpl(CotizacionConsultaRepository consultaRepository,
			VentaConsultaService ventaConsultaService, VerificadorPermisos permisos) {
		this.consultaRepository = consultaRepository;
		this.ventaConsultaService = ventaConsultaService;
		this.permisos = permisos;
	}

	@Override
	@Transactional(readOnly = true)
	public Pagina<CotizacionResumen> listar(FiltroCotizaciones filtro) {
		exigirConsulta();
		return consultaRepository.listar(filtro);
	}

	@Override
	@Transactional(readOnly = true)
	public Cotizacion obtener(String codigo) {
		exigirConsulta();
		CotizacionEncabezado encabezado = consultaRepository.encabezado(codigo);
		if (encabezado == null) {
			throw new NegocioException(HttpStatus.NOT_FOUND, "Cotización no encontrada");
		}
		return new Cotizacion(encabezado, consultaRepository.lineas(codigo), consultaRepository.revisiones(codigo),
				ventaConsultaService.deCotizacion(codigo));
	}

	private void exigirConsulta() {
		if (!permisos.tiene("ventas:cotizacion:gestionar") && !permisos.tiene("ventas:factura:consultar")) {
			throw new NegocioException(HttpStatus.FORBIDDEN, "No tiene permiso para ver cotizaciones");
		}
	}

}
