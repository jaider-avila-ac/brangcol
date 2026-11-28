package co.brangcol.compras.service.impl;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import co.brangcol.compras.model.NuevaOrden;
import co.brangcol.compras.model.Orden;
import co.brangcol.compras.repository.OrdenCompraRepository;
import co.brangcol.compras.service.OrdenCompraConsultaService;
import co.brangcol.compras.service.OrdenCompraService;
import co.brangcol.shared.error.NegocioException;

@Service
public class OrdenCompraServiceImpl implements OrdenCompraService {

	private final OrdenCompraRepository ordenRepository;

	private final OrdenCompraConsultaService consultaService;

	private final OrdenCompraJson ordenJson;

	public OrdenCompraServiceImpl(OrdenCompraRepository ordenRepository, OrdenCompraConsultaService consultaService,
			OrdenCompraJson ordenJson) {
		this.ordenRepository = ordenRepository;
		this.consultaService = consultaService;
		this.ordenJson = ordenJson;
	}

	@Override
	@Transactional
	public Orden registrar(NuevaOrden orden) {
		return consultaService.obtener(ordenRepository.registrar(ordenJson.orden(orden)));
	}

	@Override
	@Transactional
	public Orden corregir(String codigo, NuevaOrden orden) {
		ordenRepository.corregir(codigo, ordenJson.orden(orden));
		return consultaService.obtener(codigo);
	}

	@Override
	@Transactional
	public Orden anular(String codigo, String motivo) {
		if (motivo == null || motivo.trim().length() < 5 || motivo.trim().length() > 300) {
			throw new NegocioException(HttpStatus.BAD_REQUEST, "Escriba el motivo de la anulación");
		}
		ordenRepository.anular(codigo, motivo.trim());
		return consultaService.obtener(codigo);
	}

}
