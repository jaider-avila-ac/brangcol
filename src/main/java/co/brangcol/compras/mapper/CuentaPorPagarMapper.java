package co.brangcol.compras.mapper;

import java.util.ArrayList;
import java.util.List;

import org.springframework.stereotype.Component;

import co.brangcol.compras.dto.CuentaProveedorResponse;
import co.brangcol.compras.dto.DeudaProveedorResponse;
import co.brangcol.compras.model.CuentaProveedor;
import co.brangcol.compras.model.DeudaProveedor;

@Component
public class CuentaPorPagarMapper {

	private final CompraMapper compraMapper;

	public CuentaPorPagarMapper(CompraMapper compraMapper) {
		this.compraMapper = compraMapper;
	}

	public List<DeudaProveedorResponse> aDeudas(List<DeudaProveedor> deudas) {
		List<DeudaProveedorResponse> respuestas = new ArrayList<>();
		for (DeudaProveedor d : deudas) {
			respuestas.add(new DeudaProveedorResponse(d.codigo(), d.nombre(), d.vigente(), d.vencido(), d.total(),
					d.saldoFavor()));
		}
		return respuestas;
	}

	public CuentaProveedorResponse aCuenta(CuentaProveedor c) {
		return new CuentaProveedorResponse(c.codigo(), c.nombre(), c.saldoFavor(),
				compraMapper.aResumenes(c.pendientes()));
	}

}
