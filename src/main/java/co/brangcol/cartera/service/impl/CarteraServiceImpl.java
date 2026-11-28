package co.brangcol.cartera.service.impl;

import java.math.BigDecimal;
import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import co.brangcol.cartera.model.ClienteCartera;
import co.brangcol.cartera.model.EdadCliente;
import co.brangcol.cartera.model.Edades;
import co.brangcol.cartera.model.EstadoCuenta;
import co.brangcol.cartera.model.FiltroRecibos;
import co.brangcol.cartera.model.TotalesEdades;
import co.brangcol.cartera.repository.CarteraConsultaRepository;
import co.brangcol.cartera.repository.ReciboConsultaRepository;
import co.brangcol.cartera.repository.SaldoFavorRepository;
import co.brangcol.cartera.service.CarteraService;
import co.brangcol.shared.error.NegocioException;
import co.brangcol.shared.permiso.VerificadorPermisos;

@Service
public class CarteraServiceImpl implements CarteraService {

	private static final String CONSULTAR = "cartera:estado_cuenta:consultar";

	private static final int RECIBOS_EN_ESTADO = 50;

	private final CarteraConsultaRepository consultaRepository;

	private final ReciboConsultaRepository reciboConsultaRepository;

	private final SaldoFavorRepository saldoFavorRepository;

	private final VerificadorPermisos permisos;

	public CarteraServiceImpl(CarteraConsultaRepository consultaRepository, ReciboConsultaRepository reciboConsultaRepository,
			SaldoFavorRepository saldoFavorRepository, VerificadorPermisos permisos) {
		this.consultaRepository = consultaRepository;
		this.reciboConsultaRepository = reciboConsultaRepository;
		this.saldoFavorRepository = saldoFavorRepository;
		this.permisos = permisos;
	}

	@Override
	@Transactional(readOnly = true)
	public Edades edades(String texto) {
		permisos.exigir(CONSULTAR);
		List<EdadCliente> clientes = consultaRepository.edades(texto);
		BigDecimal vigente = BigDecimal.ZERO;
		BigDecimal d1 = BigDecimal.ZERO;
		BigDecimal d2 = BigDecimal.ZERO;
		BigDecimal d3 = BigDecimal.ZERO;
		BigDecimal d4 = BigDecimal.ZERO;
		BigDecimal total = BigDecimal.ZERO;
		for (EdadCliente c : clientes) {
			vigente = vigente.add(c.vigente());
			d1 = d1.add(c.dias1a30());
			d2 = d2.add(c.dias31a60());
			d3 = d3.add(c.dias61a90());
			d4 = d4.add(c.mas90());
			total = total.add(c.total());
		}
		return new Edades(new TotalesEdades(vigente, d1, d2, d3, d4, total), clientes);
	}

	@Override
	@Transactional(readOnly = true)
	public EstadoCuenta estadoCuenta(String cliente) {
		permisos.exigir(CONSULTAR);
		return armar(cliente);
	}

	@Override
	@Transactional
	public EstadoCuenta usarSaldoFavor(String cliente, String factura, BigDecimal valor) {
		if (valor == null || valor.signum() <= 0) {
			throw new NegocioException(HttpStatus.BAD_REQUEST, "Escriba el valor a usar");
		}
		saldoFavorRepository.usar(cliente, factura, valor);
		return armar(cliente);
	}

	@Override
	@Transactional
	public EstadoCuenta devolverSaldoFavor(String cliente, BigDecimal valor, String cuenta, String medio) {
		if (valor == null || valor.signum() <= 0) {
			throw new NegocioException(HttpStatus.BAD_REQUEST, "Escriba el valor a devolver");
		}
		saldoFavorRepository.devolver(cliente, valor, cuenta, medio);
		return armar(cliente);
	}

	private EstadoCuenta armar(String cliente) {
		ClienteCartera datos = consultaRepository.cliente(cliente);
		if (datos == null) {
			throw new NegocioException(HttpStatus.NOT_FOUND, "Cliente no encontrado");
		}
		return new EstadoCuenta(datos, consultaRepository.resumen(cliente), consultaRepository.facturas(cliente),
				reciboConsultaRepository.listar(new FiltroRecibos(cliente, null, 0, RECIBOS_EN_ESTADO)).items());
	}

}
