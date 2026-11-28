package co.brangcol.cartera.service.impl;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.regex.Pattern;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;

import co.brangcol.cartera.model.NuevaAplicacion;
import co.brangcol.cartera.model.NuevoMedio;
import co.brangcol.cartera.model.NuevoRecibo;
import co.brangcol.shared.error.NegocioException;
import tools.jackson.databind.json.JsonMapper;

// Valida el recibo y lo convierte al JSON de cartera.registrar_recibo
@Component
public class ReciboJson {

	private static final Pattern CODIGO = Pattern.compile("^[A-Za-z0-9]{12,16}$");

	private static final int MAXIMO = 200;

	private final JsonMapper jsonMapper;

	public ReciboJson(JsonMapper jsonMapper) {
		this.jsonMapper = jsonMapper;
	}

	public String recibo(NuevoRecibo r) {
		Map<String, Object> json = new LinkedHashMap<>();
		json.put("cliente", codigo(r.cliente(), "Elija el cliente"));
		json.put("anticipo", r.anticipo());
		if (r.fecha() != null && r.fecha().isAfter(LocalDate.now())) {
			fallar("El pago no puede tener fecha futura");
		}
		json.put("fecha", r.fecha() == null ? null : r.fecha().toString());
		if (r.observacion() != null && r.observacion().trim().length() > 300) {
			fallar("La observación es muy larga");
		}
		json.put("observacion", r.observacion() == null || r.observacion().isBlank() ? null : r.observacion().trim());
		json.put("medios", medios(r.medios()));
		json.put("facturas", facturas(r.facturas()));
		return jsonMapper.writeValueAsString(json);
	}

	private List<Map<String, Object>> medios(List<NuevoMedio> medios) {
		if (medios == null || medios.isEmpty() || medios.size() > MAXIMO) {
			fallar("Indique cómo pagó el cliente");
		}
		List<Map<String, Object>> json = new ArrayList<>();
		for (NuevoMedio m : medios) {
			if (m.valor() == null || m.valor().signum() < 0) {
				fallar("El valor de un medio de pago no es válido");
			}
			if (m.valor().signum() == 0) {
				continue;
			}
			if (m.referencia() != null && m.referencia().trim().length() > 60) {
				fallar("La referencia es muy larga");
			}
			Map<String, Object> medio = new LinkedHashMap<>();
			medio.put("medio", codigo(m.medio(), "Elija el medio de pago"));
			medio.put("cuenta", m.cuenta() == null || m.cuenta().isBlank() ? null : codigo(m.cuenta(), "La caja o el banco no es válido"));
			medio.put("valor", m.valor());
			medio.put("referencia", m.referencia() == null || m.referencia().isBlank() ? null : m.referencia().trim());
			json.add(medio);
		}
		return json;
	}

	private List<Map<String, Object>> facturas(List<NuevaAplicacion> facturas) {
		List<Map<String, Object>> json = new ArrayList<>();
		if (facturas == null) {
			return json;
		}
		if (facturas.size() > MAXIMO) {
			fallar("Un recibo se reparte hasta en " + MAXIMO + " facturas");
		}
		for (NuevaAplicacion f : facturas) {
			if (f.valor() == null || f.valor().signum() < 0) {
				fallar("El valor aplicado a una factura no es válido");
			}
			if (f.valor().signum() == 0) {
				continue;
			}
			Map<String, Object> factura = new LinkedHashMap<>();
			factura.put("factura", codigo(f.factura(), "Una de las facturas no es válida"));
			factura.put("valor", f.valor());
			json.add(factura);
		}
		return json;
	}

	private String codigo(String valor, String mensaje) {
		if (valor == null || !CODIGO.matcher(valor).matches()) {
			fallar(mensaje);
		}
		return valor;
	}

	private void fallar(String mensaje) {
		throw new NegocioException(HttpStatus.BAD_REQUEST, mensaje);
	}

}
