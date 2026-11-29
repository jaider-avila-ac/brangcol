package co.brangcol.ventas.service.impl;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.regex.Pattern;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import co.brangcol.cartera.model.NuevoMedio;
import co.brangcol.cartera.model.NuevoRecibo;
import co.brangcol.cartera.service.impl.ReciboJson;
import co.brangcol.shared.error.NegocioException;
import co.brangcol.ventas.model.CuentaAbierta;
import co.brangcol.ventas.model.CuentaEncabezado;
import co.brangcol.ventas.model.CuentaResumen;
import co.brangcol.ventas.model.LineaVenta;
import co.brangcol.ventas.model.NuevaLinea;
import co.brangcol.ventas.model.TrabajoCuenta;
import co.brangcol.ventas.repository.CuentaAbiertaRepository;
import co.brangcol.ventas.repository.CuentaConsultaRepository;
import co.brangcol.ventas.repository.VentaConsultaRepository;
import co.brangcol.ventas.service.AutorizacionService;
import co.brangcol.ventas.service.CuentaAbiertaService;

// Cuenta abierta: reusa las lineas de venta para los trabajos y los recibos de cartera para los abonos
@Service
public class CuentaAbiertaServiceImpl implements CuentaAbiertaService {

	private static final Pattern CODIGO = Pattern.compile("^[A-Za-z0-9]{12,16}$");

	private static final Set<String> ESTADOS = Set.of("ABIERTA", "FACTURADA", "ANULADA");

	private static final int MAXIMO_TRABAJOS = 20;

	private final CuentaAbiertaRepository cuentaRepository;

	private final CuentaConsultaRepository consultaRepository;

	private final VentaConsultaRepository ventaConsultaRepository;

	private final VentaJson ventaJson;

	private final ReciboJson reciboJson;

	private final AutorizacionService autorizacionService;

	public CuentaAbiertaServiceImpl(CuentaAbiertaRepository cuentaRepository, CuentaConsultaRepository consultaRepository,
			VentaConsultaRepository ventaConsultaRepository, VentaJson ventaJson, ReciboJson reciboJson,
			AutorizacionService autorizacionService) {
		this.cuentaRepository = cuentaRepository;
		this.consultaRepository = consultaRepository;
		this.ventaConsultaRepository = ventaConsultaRepository;
		this.ventaJson = ventaJson;
		this.reciboJson = reciboJson;
		this.autorizacionService = autorizacionService;
	}

	@Override
	@Transactional(readOnly = true)
	public List<CuentaResumen> listar(String estado, String texto) {
		String elegido = estado == null || estado.isBlank() ? null : estado;
		if (elegido != null && !ESTADOS.contains(elegido)) {
			fallar("El estado no es válido");
		}
		String buscado = texto == null || texto.isBlank() ? null : texto.trim();
		return consultaRepository.listar(elegido, buscado);
	}

	@Override
	@Transactional(readOnly = true)
	public CuentaAbierta obtener(String codigo) {
		CuentaEncabezado encabezado = consultaRepository.encabezado(codigo);
		if (encabezado == null) {
			throw new NegocioException(HttpStatus.NOT_FOUND, "Cuenta no encontrada");
		}
		List<TrabajoCuenta> trabajos = new ArrayList<>();
		if (encabezado.facturaBorrador() != null) {
			Map<Integer, LocalDate> fechas = consultaRepository.fechasTrabajos(encabezado.facturaBorrador());
			for (LineaVenta l : ventaConsultaRepository.lineas(encabezado.facturaBorrador())) {
				trabajos.add(new TrabajoCuenta(fechas.get(l.orden()), l));
			}
		}
		return new CuentaAbierta(encabezado, trabajos, consultaRepository.abonos(codigo));
	}

	@Override
	@Transactional
	public CuentaAbierta abrir(String cliente, String observaciones) {
		if (cliente == null || !CODIGO.matcher(cliente).matches()) {
			fallar("Elija el cliente");
		}
		if (observaciones != null && observaciones.length() > 1000) {
			fallar("Las observaciones admiten hasta 1000 caracteres");
		}
		return obtener(cuentaRepository.abrir(cliente, observaciones == null || observaciones.isBlank() ? null : observaciones.trim()));
	}

	@Override
	@Transactional
	public CuentaAbierta agregarTrabajos(String codigo, List<NuevaLinea> lineas, String autorizacion) {
		if (lineas != null && lineas.size() > MAXIMO_TRABAJOS) {
			fallar("Agregue hasta " + MAXIMO_TRABAJOS + " trabajos a la vez");
		}
		autorizacionService.usar(autorizacion);
		cuentaRepository.agregarTrabajo(codigo, ventaJson.lineasJson(lineas));
		return obtener(codigo);
	}

	@Override
	@Transactional
	public CuentaAbierta quitarTrabajo(String codigo, int orden) {
		cuentaRepository.quitarTrabajo(codigo, orden);
		return obtener(codigo);
	}

	@Override
	@Transactional
	public CuentaAbierta abonar(String codigo, LocalDate fecha, String observacion, List<NuevoMedio> medios) {
		String cliente = cuentaRepository.cliente(codigo);
		cuentaRepository.abonar(codigo, reciboJson.recibo(new NuevoRecibo(cliente, true, fecha, observacion, medios, List.of())));
		return obtener(codigo);
	}

	@Override
	@Transactional
	public CuentaAbierta facturar(String codigo, LocalDate vencimiento) {
		if (vencimiento != null && vencimiento.isBefore(LocalDate.now())) {
			fallar("El vencimiento no puede ser anterior a hoy");
		}
		cuentaRepository.facturar(codigo, vencimiento);
		return obtener(codigo);
	}

	@Override
	@Transactional
	public CuentaAbierta anular(String codigo, String motivo) {
		cuentaRepository.anular(codigo, motivo);
		return obtener(codigo);
	}

	private void fallar(String mensaje) {
		throw new NegocioException(HttpStatus.BAD_REQUEST, mensaje);
	}

}
