package co.brangcol.compras.service.impl;

import java.math.BigDecimal;
import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import co.brangcol.compras.model.Compra;
import co.brangcol.compras.model.LineaDevolucion;
import co.brangcol.compras.model.NuevaCompra;
import co.brangcol.compras.repository.CompraRepository;
import co.brangcol.compras.service.CompraConsultaService;
import co.brangcol.compras.service.CompraService;
import co.brangcol.shared.error.NegocioException;

@Service
public class CompraServiceImpl implements CompraService {

	private static final int MAXIMO_MOTIVO = 300;

	private final CompraRepository compraRepository;

	private final CompraConsultaService consultaService;

	private final CompraJson compraJson;

	public CompraServiceImpl(CompraRepository compraRepository, CompraConsultaService consultaService,
			CompraJson compraJson) {
		this.compraRepository = compraRepository;
		this.consultaService = consultaService;
		this.compraJson = compraJson;
	}

	@Override
	@Transactional
	public Compra registrar(NuevaCompra compra) {
		String codigo = compraRepository.registrar(compraJson.compra(compra));
		return consultaService.obtener(codigo);
	}

	@Override
	@Transactional
	public Compra anular(String codigo, String motivo) {
		compraRepository.anular(codigo, motivo(motivo, "Escriba el motivo de la anulación"));
		return consultaService.obtener(codigo);
	}

	@Override
	@Transactional
	public Compra devolver(String codigo, String motivo, List<LineaDevolucion> lineas) {
		String json = compraJson.devolucion(lineas);
		compraRepository.devolver(codigo, motivo(motivo, "Escriba el motivo de la devolución"), json);
		return consultaService.obtener(codigo);
	}

	@Override
	@Transactional
	public Compra usarSaldoFavor(String codigo, BigDecimal valor) {
		if (valor == null || valor.signum() <= 0) {
			throw new NegocioException(HttpStatus.BAD_REQUEST, "Escriba el valor a cruzar");
		}
		compraRepository.usarSaldoFavor(codigo, valor);
		return consultaService.obtener(codigo);
	}

	private String motivo(String motivo, String mensaje) {
		if (motivo == null || motivo.isBlank()) {
			throw new NegocioException(HttpStatus.BAD_REQUEST, mensaje);
		}
		String limpio = motivo.trim();
		if (limpio.length() > MAXIMO_MOTIVO) {
			throw new NegocioException(HttpStatus.BAD_REQUEST, "El motivo es muy largo");
		}
		return limpio;
	}

}
