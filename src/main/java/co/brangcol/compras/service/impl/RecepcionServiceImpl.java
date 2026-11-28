package co.brangcol.compras.service.impl;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import co.brangcol.compras.model.Compra;
import co.brangcol.compras.model.NuevaRecepcion;
import co.brangcol.compras.repository.RecepcionRepository;
import co.brangcol.compras.service.CompraConsultaService;
import co.brangcol.compras.service.RecepcionService;
import co.brangcol.shared.error.NegocioException;

@Service
public class RecepcionServiceImpl implements RecepcionService {

	private final RecepcionRepository recepcionRepository;

	private final CompraConsultaService consultaService;

	private final OrdenCompraJson ordenJson;

	public RecepcionServiceImpl(RecepcionRepository recepcionRepository, CompraConsultaService consultaService,
			OrdenCompraJson ordenJson) {
		this.recepcionRepository = recepcionRepository;
		this.consultaService = consultaService;
		this.ordenJson = ordenJson;
	}

	@Override
	@Transactional
	public Compra recibir(String compra, NuevaRecepcion recepcion) {
		recepcionRepository.recibir(compra, ordenJson.recepcion(recepcion));
		return consultaService.obtener(compra);
	}

	@Override
	@Transactional
	public Compra anular(String recepcion, String motivo) {
		if (motivo == null || motivo.trim().length() < 5 || motivo.trim().length() > 300) {
			throw new NegocioException(HttpStatus.BAD_REQUEST, "Escriba el motivo de la anulación");
		}
		String compra = recepcionRepository.compraDe(recepcion);
		recepcionRepository.anular(recepcion, motivo.trim());
		return consultaService.obtener(compra);
	}

}
