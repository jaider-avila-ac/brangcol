package co.brangcol.cartera.mapper;

import java.util.ArrayList;
import java.util.List;

import org.springframework.stereotype.Component;

import co.brangcol.cartera.dto.AplicacionReciboResponse;
import co.brangcol.cartera.dto.AplicacionRequest;
import co.brangcol.cartera.dto.MedioReciboResponse;
import co.brangcol.cartera.dto.MedioRequest;
import co.brangcol.cartera.dto.ReciboRequest;
import co.brangcol.cartera.dto.ReciboResponse;
import co.brangcol.cartera.dto.ReciboResumenResponse;
import co.brangcol.cartera.model.AplicacionRecibo;
import co.brangcol.cartera.model.MedioRecibo;
import co.brangcol.cartera.model.NuevaAplicacion;
import co.brangcol.cartera.model.NuevoMedio;
import co.brangcol.cartera.model.NuevoRecibo;
import co.brangcol.cartera.model.Pagina;
import co.brangcol.cartera.model.Recibo;
import co.brangcol.cartera.model.ReciboEncabezado;
import co.brangcol.cartera.model.ReciboResumen;
import co.brangcol.shared.web.PageResponse;

@Component
public class ReciboMapper {

	public NuevoRecibo aNuevo(ReciboRequest r) {
		List<NuevoMedio> medios = new ArrayList<>();
		if (r.medios() != null) {
			for (MedioRequest m : r.medios()) {
				medios.add(new NuevoMedio(m.medio(), m.cuenta(), m.valor(), m.referencia()));
			}
		}
		List<NuevaAplicacion> facturas = new ArrayList<>();
		if (r.facturas() != null) {
			for (AplicacionRequest f : r.facturas()) {
				facturas.add(new NuevaAplicacion(f.factura(), f.valor()));
			}
		}
		return new NuevoRecibo(r.cliente(), Boolean.TRUE.equals(r.anticipo()), r.fecha(), r.observacion(), medios,
				facturas);
	}

	public List<ReciboResumenResponse> aResumenes(List<ReciboResumen> recibos) {
		List<ReciboResumenResponse> respuestas = new ArrayList<>();
		for (ReciboResumen r : recibos) {
			respuestas.add(new ReciboResumenResponse(r.codigo(), r.numero(), r.tipo(), r.fecha(), r.cliente(), r.valor(),
					r.aplicado(), r.aFavor(), r.estado()));
		}
		return respuestas;
	}

	public PageResponse<ReciboResumenResponse> aPagina(Pagina<ReciboResumen> pagina, int numero, int tamano) {
		int paginas = (int) ((pagina.total() + tamano - 1) / tamano);
		return new PageResponse<>(aResumenes(pagina.items()), numero, tamano, pagina.total(), paginas);
	}

	public ReciboResponse aRespuesta(Recibo recibo) {
		ReciboEncabezado e = recibo.encabezado();
		List<MedioReciboResponse> medios = new ArrayList<>();
		for (MedioRecibo m : recibo.medios()) {
			medios.add(new MedioReciboResponse(m.medio(), m.cuenta(), m.referencia(), m.valor()));
		}
		List<AplicacionReciboResponse> facturas = new ArrayList<>();
		for (AplicacionRecibo a : recibo.facturas()) {
			facturas.add(new AplicacionReciboResponse(a.factura(), a.numero(), a.valor(), a.saldoAntes(), a.saldoDespues()));
		}
		return new ReciboResponse(e.codigo(), e.numero(), e.tipo(), e.fecha(), e.clienteCodigo(), e.cliente(),
				e.clienteDocumento(), e.valor(), e.aplicado(), e.aFavor(), e.estado(), e.observacion(),
				e.motivoAnulacion(), e.recibidoPor(), e.cuenta(), e.cuentaNumero(), e.saldoAntes(), e.saldoDespues(), medios,
				facturas);
	}

}
