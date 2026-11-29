package co.brangcol.ventas.service.impl;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import co.brangcol.ventas.model.Cotizacion;
import co.brangcol.ventas.model.NuevaCotizacion;
import co.brangcol.ventas.repository.CotizacionRepository;
import co.brangcol.ventas.service.CotizacionConsultaService;
import co.brangcol.ventas.service.AutorizacionService;
import co.brangcol.ventas.service.CotizacionService;

@Service
public class CotizacionServiceImpl implements CotizacionService {

	private final CotizacionRepository cotizacionRepository;

	private final CotizacionConsultaService consultaService;

	private final VentaJson ventaJson;

	private final AutorizacionService autorizacionService;

	public CotizacionServiceImpl(CotizacionRepository cotizacionRepository, CotizacionConsultaService consultaService,
			VentaJson ventaJson, AutorizacionService autorizacionService) {
		this.cotizacionRepository = cotizacionRepository;
		this.consultaService = consultaService;
		this.ventaJson = ventaJson;
		this.autorizacionService = autorizacionService;
	}

	@Override
	@Transactional
	public Cotizacion registrar(NuevaCotizacion cotizacion) {
		autorizacionService.usar(cotizacion.autorizacion());
		String codigo = cotizacionRepository.registrar(ventaJson.cotizacion(cotizacion));
		return consultaService.obtener(codigo);
	}

	@Override
	@Transactional
	public Cotizacion corregir(String codigo, NuevaCotizacion cotizacion) {
		autorizacionService.usar(cotizacion.autorizacion());
		cotizacionRepository.corregir(codigo, ventaJson.cotizacion(cotizacion));
		return consultaService.obtener(codigo);
	}

	@Override
	@Transactional
	public Cotizacion anular(String codigo, String motivo) {
		cotizacionRepository.anular(codigo, Motivo.limpio(motivo));
		return consultaService.obtener(codigo);
	}

}
