package co.brangcol.compras.service.impl;

import java.util.regex.Pattern;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import co.brangcol.compras.model.NuevoPago;
import co.brangcol.compras.model.Pagina;
import co.brangcol.compras.model.PagoProveedor;
import co.brangcol.compras.repository.PagoProveedorRepository;
import co.brangcol.compras.service.PagoProveedorService;
import co.brangcol.shared.error.NegocioException;
import co.brangcol.shared.permiso.VerificadorPermisos;
import co.brangcol.shared.numero.Numeros;

@Service
public class PagoProveedorServiceImpl implements PagoProveedorService {

	private static final Pattern CODIGO = Pattern.compile("^[A-Za-z0-9]{12,16}$");

	private final PagoProveedorRepository pagoRepository;

	private final CompraJson compraJson;

	private final VerificadorPermisos permisos;

	public PagoProveedorServiceImpl(PagoProveedorRepository pagoRepository, CompraJson compraJson,
			VerificadorPermisos permisos) {
		this.pagoRepository = pagoRepository;
		this.compraJson = compraJson;
		this.permisos = permisos;
	}

	@Override
	@Transactional
	public PagoProveedor pagar(NuevoPago pago) {
		permisos.exigir("compras:pago:gestionar");
		codigo(pago.proveedor(), "Elija el proveedor");
		codigo(pago.cuenta(), "Elija la caja o el banco de donde sale el dinero");
		codigo(pago.medio(), "Elija el medio de pago");
		Numeros.mayorQueCero(pago.valor(), "Escriba el valor del pago");
		String referencia = pago.referencia() == null || pago.referencia().isBlank() ? null : pago.referencia().trim();
		if (referencia != null && referencia.length() > 60) {
			fallar("La referencia es muy larga");
		}
		String abonos = pago.anticipo() ? null : compraJson.abonos(pago.compras());
		String codigo = pagoRepository.pagar(pago.proveedor(), pago.valor(), pago.cuenta(), pago.medio(), referencia,
				abonos, pago.anticipo());
		return pagoRepository.obtener(codigo);
	}

	@Override
	@Transactional
	public PagoProveedor anular(String codigo, String motivo) {
		permisos.exigir("compras:pago:gestionar");
		if (motivo == null || motivo.isBlank()) {
			fallar("Escriba el motivo de la anulación");
		}
		pagoRepository.anular(codigo, motivo.trim());
		return pagoRepository.obtener(codigo);
	}

	@Override
	@Transactional(readOnly = true)
	public Pagina<PagoProveedor> listar(int pagina, int tamano) {
		permisos.exigir("compras:compra:consultar");
		return pagoRepository.listar(pagina, tamano);
	}

	private void codigo(String valor, String mensaje) {
		if (valor == null || !CODIGO.matcher(valor).matches()) {
			fallar(mensaje);
		}
	}

	private void fallar(String mensaje) {
		throw new NegocioException(HttpStatus.BAD_REQUEST, mensaje);
	}

}
