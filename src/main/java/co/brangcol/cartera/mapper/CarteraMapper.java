package co.brangcol.cartera.mapper;

import java.util.ArrayList;
import java.util.List;

import org.springframework.stereotype.Component;

import co.brangcol.cartera.dto.ClienteCarteraResponse;
import co.brangcol.cartera.dto.EdadClienteResponse;
import co.brangcol.cartera.dto.EdadesResponse;
import co.brangcol.cartera.dto.EstadoCuentaResponse;
import co.brangcol.cartera.dto.FacturaCarteraResponse;
import co.brangcol.cartera.dto.ResumenCarteraResponse;
import co.brangcol.cartera.dto.TotalesEdadesResponse;
import co.brangcol.cartera.model.ClienteCartera;
import co.brangcol.cartera.model.EdadCliente;
import co.brangcol.cartera.model.Edades;
import co.brangcol.cartera.model.EstadoCuenta;
import co.brangcol.cartera.model.FacturaCartera;
import co.brangcol.cartera.model.ResumenCartera;
import co.brangcol.cartera.model.TotalesEdades;

@Component
public class CarteraMapper {

	private final ReciboMapper reciboMapper;

	public CarteraMapper(ReciboMapper reciboMapper) {
		this.reciboMapper = reciboMapper;
	}

	public EdadesResponse aEdades(Edades edades) {
		TotalesEdades t = edades.totales();
		List<EdadClienteResponse> clientes = new ArrayList<>();
		for (EdadCliente c : edades.clientes()) {
			clientes.add(new EdadClienteResponse(c.codigo(), c.nombre(), c.documento(), c.vigente(), c.dias1a30(),
					c.dias31a60(), c.dias61a90(), c.mas90(), c.total(), c.saldoFavor()));
		}
		return new EdadesResponse(new TotalesEdadesResponse(t.vigente(), t.dias1a30(), t.dias31a60(), t.dias61a90(),
				t.mas90(), t.total()), clientes);
	}

	public EstadoCuentaResponse aEstadoCuenta(EstadoCuenta e) {
		ClienteCartera c = e.cliente();
		ResumenCartera r = e.resumen();
		List<FacturaCarteraResponse> facturas = new ArrayList<>();
		for (FacturaCartera f : e.facturas()) {
			facturas.add(new FacturaCarteraResponse(f.codigo(), f.numero(), f.clase(), f.fecha(), f.vencimiento(),
					f.total(), f.pagado(), f.saldo(), f.estado(), f.diasVencida()));
		}
		return new EstadoCuentaResponse(
				new ClienteCarteraResponse(c.codigo(), c.nombre(), c.documento(), c.direccion(), c.telefono(), c.correo()),
				new ResumenCarteraResponse(r.facturado(), r.pagado(), r.notasCredito(), r.debe(), r.vencido(),
						r.saldoFavor()),
				facturas, reciboMapper.aResumenes(e.recibos()));
	}

}
