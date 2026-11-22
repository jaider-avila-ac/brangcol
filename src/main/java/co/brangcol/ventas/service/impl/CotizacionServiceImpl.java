package co.brangcol.ventas.service.impl;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import co.brangcol.ventas.model.Cotizacion;
import co.brangcol.ventas.model.NuevaCotizacion;
import co.brangcol.ventas.repository.CotizacionRepository;
import co.brangcol.ventas.service.CotizacionConsultaService;
import co.brangcol.ventas.service.CotizacionService;

@Service
public class CotizacionServiceImpl implements CotizacionService {

	private final CotizacionRepository cotizacionRepository;

	private final CotizacionConsultaService consultaService;

	private final VentaJson ventaJson;

	public CotizacionServiceImpl(CotizacionRepository cotizacionRepository, CotizacionConsultaService consultaService,
			VentaJson ventaJson) {
		this.cotizacionRepository = cotizacionRepository;
		this.consultaService = consultaService;
		this.ventaJson = ventaJson;
	}

	@Override
	@Transactional
	public Cotizacion registrar(NuevaCotizacion cotizacion) {
		String codigo = cotizacionRepository.registrar(ventaJson.cotizacion(cotizacion));
		return consultaService.obtener(codigo);
	}

	@Override
	@Transactional
	public Cotizacion corregir(String codigo, NuevaCotizacion cotizacion) {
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
