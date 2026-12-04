package co.brangcol.ventas.service.impl;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import co.brangcol.shared.error.NegocioException;
import co.brangcol.shared.permiso.VerificadorPermisos;
import co.brangcol.ventas.model.FiltroVentas;
import co.brangcol.ventas.model.Pagina;
import co.brangcol.ventas.model.Vendedor;
import co.brangcol.ventas.model.Venta;
import co.brangcol.ventas.model.VentaEncabezado;
import co.brangcol.ventas.model.VentaResumen;
import co.brangcol.ventas.repository.VendedorRepository;
import co.brangcol.ventas.repository.VentaConsultaRepository;
import co.brangcol.ventas.service.VentaConsultaService;
import java.time.LocalDate;
import co.brangcol.ventas.model.ResumenDia;

@Service
public class VentaConsultaServiceImpl implements VentaConsultaService {

	private final VentaConsultaRepository consultaRepository;

	private final VendedorRepository vendedorRepository;

	private final VerificadorPermisos permisos;

	public VentaConsultaServiceImpl(VentaConsultaRepository consultaRepository, VendedorRepository vendedorRepository,
			VerificadorPermisos permisos) {
		this.consultaRepository = consultaRepository;
		this.vendedorRepository = vendedorRepository;
		this.permisos = permisos;
	}

	@Override
	@Transactional(readOnly = true)
	public Pagina<VentaResumen> listar(FiltroVentas filtro) {
		exigirConsulta();
		return consultaRepository.listar(filtro);
	}

	@Override
	@Transactional(readOnly = true)
	public ResumenDia resumenDelDia(LocalDate fecha, String clase) {
		exigirConsulta();
		return consultaRepository.resumenDelDia(fecha == null ? LocalDate.now() : fecha, clase);
	}

	@Override
	@Transactional(readOnly = true)
	public Venta obtener(String codigo) {
		exigirConsulta();
		VentaEncabezado encabezado = consultaRepository.encabezado(codigo);
		if (encabezado == null) {
			throw new NegocioException(HttpStatus.NOT_FOUND, "Venta no encontrada");
		}
		return new Venta(encabezado, consultaRepository.lineas(codigo), consultaRepository.pagos(codigo),
				consultaRepository.notas(codigo));
	}

	@Override
	@Transactional(readOnly = true)
	public List<VentaResumen> deCotizacion(String cotizacion) {
		return consultaRepository.deCotizacion(cotizacion);
	}

	@Override
	@Transactional(readOnly = true)
	public List<Vendedor> vendedores() {
		return vendedorRepository.disponibles();
	}

	private void exigirConsulta() {
		if (!permisos.tiene("ventas:factura:consultar") && !permisos.tiene("ventas:pos:vender")) {
			throw new NegocioException(HttpStatus.FORBIDDEN, "No tiene permiso para ver ventas");
		}
	}

}
