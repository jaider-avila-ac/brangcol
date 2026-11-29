package co.brangcol.ventas.mapper;

import java.util.ArrayList;
import java.util.List;

import org.springframework.stereotype.Component;

import co.brangcol.cartera.dto.MedioRequest;
import co.brangcol.cartera.model.NuevoMedio;
import co.brangcol.ventas.dto.AbonoCuentaResponse;
import co.brangcol.ventas.dto.CuentaResponse;
import co.brangcol.ventas.dto.CuentaResumenResponse;
import co.brangcol.ventas.dto.LineaVentaResponse;
import co.brangcol.ventas.dto.TrabajoCuentaResponse;
import co.brangcol.ventas.model.AbonoCuenta;
import co.brangcol.ventas.model.CuentaAbierta;
import co.brangcol.ventas.model.CuentaEncabezado;
import co.brangcol.ventas.model.CuentaResumen;
import co.brangcol.ventas.model.LineaVenta;
import co.brangcol.ventas.model.TrabajoCuenta;

@Component
public class CuentaAbiertaMapper {

	private final VentaMapper ventaMapper;

	public CuentaAbiertaMapper(VentaMapper ventaMapper) {
		this.ventaMapper = ventaMapper;
	}

	public CuentaResumenResponse aResumen(CuentaResumen c) {
		return new CuentaResumenResponse(c.codigo(), c.numero(), c.fecha(), c.clienteCodigo(), c.cliente(), c.estado(),
				c.trabajos(), c.total(), c.abonado(), c.falta(), c.factura(), c.facturaNumero());
	}

	public CuentaResponse aRespuesta(CuentaAbierta cuenta) {
		CuentaEncabezado e = cuenta.encabezado();
		List<TrabajoCuentaResponse> trabajos = new ArrayList<>();
		for (TrabajoCuenta t : cuenta.trabajos()) {
			LineaVenta l = t.linea();
			trabajos.add(new TrabajoCuentaResponse(t.fecha(), new LineaVentaResponse(l.orden(), l.item(), l.descripcion(),
					l.cantidad(), l.unidad(), l.precio(), l.descuentoPorcentaje(), l.impuestoPorcentaje(), l.subtotal(),
					l.descuento(), l.impuesto(), l.total(), ventaMapper.aMedida(l.medida()))));
		}
		List<AbonoCuentaResponse> abonos = new ArrayList<>();
		for (AbonoCuenta a : cuenta.abonos()) {
			abonos.add(new AbonoCuentaResponse(a.codigo(), a.numero(), a.fecha(), a.medios(), a.valor(), a.estado(),
					a.saldoAntes(), a.saldoDespues()));
		}
		return new CuentaResponse(aResumen(e.resumen()), e.clienteDocumento(), e.clienteDireccion(), e.clienteTelefono(),
				e.clienteCorreo(), e.observaciones(), e.motivoAnulacion(), trabajos, abonos);
	}

	public List<NuevoMedio> aMedios(List<MedioRequest> medios) {
		List<NuevoMedio> lista = new ArrayList<>();
		if (medios != null) {
			for (MedioRequest m : medios) {
				lista.add(new NuevoMedio(m.medio(), m.cuenta(), m.valor(), m.referencia()));
			}
		}
		return lista;
	}

}
