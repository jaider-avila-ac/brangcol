package co.brangcol.tesoreria.service.impl;

import java.math.BigDecimal;
import java.util.List;
import java.util.Set;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import co.brangcol.parametro.service.BancoService;
import co.brangcol.shared.error.NegocioException;
import co.brangcol.shared.permiso.VerificadorPermisos;
import co.brangcol.tesoreria.model.Caja;
import co.brangcol.tesoreria.model.DatosCaja;
import co.brangcol.tesoreria.repository.CajaRepository;
import co.brangcol.tesoreria.service.CajaService;

@Service
public class CajaServiceImpl implements CajaService {

	private static final Set<String> TIPOS = Set.of("CAJA_GENERAL", "CAJA_POS", "CAJA_MENOR", "BANCO");

	private static final Set<String> TIPOS_CUENTA = Set.of("AHORROS", "CORRIENTE", "BILLETERA");

	private final CajaRepository cajaRepository;

	private final BancoService bancoService;

	private final VerificadorPermisos permisos;

	public CajaServiceImpl(CajaRepository cajaRepository, BancoService bancoService, VerificadorPermisos permisos) {
		this.cajaRepository = cajaRepository;
		this.bancoService = bancoService;
		this.permisos = permisos;
	}

	@Override
	@Transactional(readOnly = true)
	public List<Caja> listar() {
		permisos.exigir("tesoreria:movimiento:consultar");
		return cajaRepository.listar();
	}

	@Override
	@Transactional
	public List<Caja> crear(DatosCaja datos) {
		if (!TIPOS.contains(datos.tipo())) {
			fallar("Elija si es una caja o una cuenta bancaria");
		}
		validar(datos, datos.tipo(), null);
		String codigo = cajaRepository.crear(datos);
		guardarDetalle(codigo, datos.tipo(), datos);
		return cajaRepository.listar();
	}

	@Override
	@Transactional
	public List<Caja> actualizar(String codigo, DatosCaja datos) {
		String tipo = cajaRepository.tipo(codigo);
		if (tipo == null) {
			throw new NegocioException(HttpStatus.NOT_FOUND, "Caja o cuenta no encontrada");
		}
		if (datos.activa() == null) {
			fallar("Indique si está activa");
		}
		validar(datos, tipo, codigo);
		cajaRepository.actualizar(codigo, datos);
		guardarDetalle(codigo, tipo, datos);
		return cajaRepository.listar();
	}

	private void validar(DatosCaja d, String tipo, String codigo) {
		if (d.nombre() == null || d.nombre().isBlank()) {
			fallar("Escriba el nombre");
		}
		if (cajaRepository.nombreUsado(d.nombre(), codigo)) {
			throw new NegocioException(HttpStatus.CONFLICT, "Ya existe una caja o cuenta con ese nombre");
		}
		if ("BANCO".equals(tipo)) {
			bancoService.validar(d.banco());
			if (d.numeroCuenta() == null || !d.numeroCuenta().matches("^[0-9-]{4,30}$")) {
				fallar("Escriba el número de la cuenta (solo números y guiones)");
			}
			if (!TIPOS_CUENTA.contains(d.tipoCuenta())) {
				fallar("Elija si es de ahorros, corriente o billetera");
			}
		}
		if ("CAJA_MENOR".equals(tipo) && (d.montoFondo() == null || d.montoFondo().compareTo(BigDecimal.ZERO) <= 0)) {
			fallar("Escriba el monto del fondo de la caja menor");
		}
	}

	private void guardarDetalle(String codigo, String tipo, DatosCaja datos) {
		if ("BANCO".equals(tipo)) {
			cajaRepository.guardarBanco(codigo, datos);
		}
		if ("CAJA_MENOR".equals(tipo)) {
			cajaRepository.guardarFondo(codigo, datos);
		}
	}

	private void fallar(String mensaje) {
		throw new NegocioException(HttpStatus.BAD_REQUEST, mensaje);
	}

}
