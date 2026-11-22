package co.brangcol.ventas.service.impl;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import co.brangcol.ventas.model.NuevaVenta;
import co.brangcol.ventas.model.Venta;
import co.brangcol.ventas.repository.VentaRepository;
import co.brangcol.ventas.service.VentaConsultaService;
import co.brangcol.ventas.service.VentaService;

@Service
public class VentaServiceImpl implements VentaService {

	private final VentaRepository ventaRepository;

	private final VentaConsultaService consultaService;

	private final VentaJson ventaJson;

	public VentaServiceImpl(VentaRepository ventaRepository, VentaConsultaService consultaService, VentaJson ventaJson) {
		this.ventaRepository = ventaRepository;
		this.consultaService = consultaService;
		this.ventaJson = ventaJson;
	}

	@Override
	@Transactional
	public Venta registrar(NuevaVenta venta) {
		String codigo = ventaRepository.registrar(ventaJson.venta(venta));
		return consultaService.obtener(codigo);
	}

	@Override
	@Transactional
	public Venta anular(String codigo, String motivo) {
		ventaRepository.anular(codigo, Motivo.limpio(motivo));
		return consultaService.obtener(codigo);
	}

}
