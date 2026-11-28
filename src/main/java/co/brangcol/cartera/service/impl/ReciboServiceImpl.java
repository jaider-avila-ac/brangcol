package co.brangcol.cartera.service.impl;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import co.brangcol.cartera.model.FiltroRecibos;
import co.brangcol.cartera.model.NuevoRecibo;
import co.brangcol.cartera.model.Pagina;
import co.brangcol.cartera.model.Recibo;
import co.brangcol.cartera.model.ReciboEncabezado;
import co.brangcol.cartera.model.ReciboResumen;
import co.brangcol.cartera.repository.ReciboConsultaRepository;
import co.brangcol.cartera.repository.ReciboRepository;
import co.brangcol.cartera.service.ReciboService;
import co.brangcol.shared.error.NegocioException;
import co.brangcol.shared.permiso.VerificadorPermisos;

@Service
public class ReciboServiceImpl implements ReciboService {

	private static final String CONSULTAR = "cartera:estado_cuenta:consultar";

	private final ReciboRepository reciboRepository;

	private final ReciboConsultaRepository consultaRepository;

	private final ReciboJson reciboJson;

	private final VerificadorPermisos permisos;

	public ReciboServiceImpl(ReciboRepository reciboRepository, ReciboConsultaRepository consultaRepository,
			ReciboJson reciboJson, VerificadorPermisos permisos) {
		this.reciboRepository = reciboRepository;
		this.consultaRepository = consultaRepository;
		this.reciboJson = reciboJson;
		this.permisos = permisos;
	}

	@Override
	@Transactional(readOnly = true)
	public Pagina<ReciboResumen> listar(FiltroRecibos filtro) {
		permisos.exigir(CONSULTAR);
		return consultaRepository.listar(filtro);
	}

	@Override
	@Transactional(readOnly = true)
	public Recibo obtener(String codigo) {
		if (!permisos.tiene(CONSULTAR) && !permisos.tiene("cartera:pago:registrar")) {
			throw new NegocioException(HttpStatus.FORBIDDEN, "No tiene permiso para ver recibos");
		}
		return armar(codigo);
	}

	@Override
	@Transactional
	public Recibo registrar(NuevoRecibo recibo) {
		return armar(reciboRepository.registrar(reciboJson.recibo(recibo)));
	}

	@Override
	@Transactional
	public Recibo anular(String codigo, String motivo) {
		if (motivo == null || motivo.trim().length() < 5) {
			throw new NegocioException(HttpStatus.BAD_REQUEST, "Escriba el motivo de la anulación");
		}
		if (motivo.trim().length() > 300) {
			throw new NegocioException(HttpStatus.BAD_REQUEST, "El motivo es muy largo");
		}
		reciboRepository.anular(codigo, motivo.trim());
		return armar(codigo);
	}

	private Recibo armar(String codigo) {
		ReciboEncabezado encabezado = consultaRepository.encabezado(codigo);
		if (encabezado == null) {
			throw new NegocioException(HttpStatus.NOT_FOUND, "Recibo no encontrado");
		}
		return new Recibo(encabezado, consultaRepository.medios(codigo), consultaRepository.facturas(codigo));
	}

}
