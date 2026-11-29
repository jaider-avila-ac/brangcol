package co.brangcol.tesoreria.service.impl;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.regex.Pattern;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;

import co.brangcol.shared.error.NegocioException;
import co.brangcol.tesoreria.model.NuevoGasto;
import co.brangcol.tesoreria.model.NuevoIngreso;
import co.brangcol.tesoreria.model.NuevoTraslado;
import co.brangcol.shared.numero.Numeros;
import tools.jackson.databind.json.JsonMapper;

// Valida ingresos, gastos y traslados y los convierte al JSON de las funciones de tesoreria
@Component
public class MovimientoDineroJson {

	private static final Pattern CODIGO = Pattern.compile("^[A-Za-z0-9]{12,16}$");

	private final JsonMapper jsonMapper;

	public MovimientoDineroJson(JsonMapper jsonMapper) {
		this.jsonMapper = jsonMapper;
	}

	public String ingreso(NuevoIngreso i) {
		Map<String, Object> json = new LinkedHashMap<>();
		json.put("concepto", codigo(i.concepto(), "Elija el concepto del ingreso"));
		json.put("valor", valor(i.valor()));
		json.put("cuenta", codigo(i.cuenta(), "Elija la caja o el banco donde entra el dinero"));
		json.put("medio", codigo(i.medio(), "Elija el medio de pago"));
		json.put("tercero", opcional(i.tercero(), "El tercero no es válido"));
		json.put("descripcion", texto(i.descripcion(), 300, "Describa el ingreso"));
		json.put("fecha", fecha(i.fecha()));
		json.put("referencia", referencia(i.referencia()));
		return jsonMapper.writeValueAsString(json);
	}

	public String gasto(NuevoGasto g) {
		Map<String, Object> json = new LinkedHashMap<>();
		json.put("concepto", codigo(g.concepto(), "Elija el concepto del gasto"));
		json.put("valor", valor(g.valor()));
		json.put("cuenta", codigo(g.cuenta(), "Elija la caja o el banco de donde sale el dinero"));
		json.put("medio", codigo(g.medio(), "Elija el medio de pago"));
		json.put("proveedor", opcional(g.proveedor(), "El proveedor no es válido"));
		json.put("descripcion", texto(g.descripcion(), 300, "Describa el gasto"));
		json.put("fecha", fecha(g.fecha()));
		json.put("referencia", referencia(g.referencia()));
		return jsonMapper.writeValueAsString(json);
	}

	public String traslado(NuevoTraslado t) {
		Map<String, Object> json = new LinkedHashMap<>();
		json.put("origen", codigo(t.origen(), "Elija de dónde sale el dinero"));
		json.put("destino", codigo(t.destino(), "Elija a dónde llega el dinero"));
		if (t.origen().equals(t.destino())) {
			fallar("El origen y el destino deben ser distintos");
		}
		json.put("valor", valor(t.valor()));
		json.put("medio", codigo(t.medio(), "Elija el medio"));
		json.put("descripcion", t.descripcion() == null || t.descripcion().isBlank() ? null : texto(t.descripcion(), 300, ""));
		json.put("fecha", fecha(t.fecha()));
		return jsonMapper.writeValueAsString(json);
	}

	private BigDecimal valor(BigDecimal valor) {
		Numeros.mayorQueCero(valor, "Escriba el valor");
		return valor;
	}

	private String fecha(LocalDate fecha) {
		if (fecha == null) {
			return null;
		}
		if (fecha.isAfter(LocalDate.now())) {
			fallar("La fecha no puede ser futura");
		}
		return fecha.toString();
	}

	private String referencia(String referencia) {
		if (referencia == null || referencia.isBlank()) {
			return null;
		}
		if (referencia.trim().length() > 60) {
			fallar("La referencia es muy larga");
		}
		return referencia.trim();
	}

	private String texto(String valor, int maximo, String mensaje) {
		if (valor == null || valor.isBlank()) {
			fallar(mensaje);
		}
		if (valor.trim().length() > maximo) {
			fallar("La descripción es muy larga");
		}
		return valor.trim();
	}

	private String codigo(String valor, String mensaje) {
		if (valor == null || !CODIGO.matcher(valor).matches()) {
			fallar(mensaje);
		}
		return valor;
	}

	private String opcional(String valor, String mensaje) {
		if (valor == null || valor.isBlank()) {
			return null;
		}
		return codigo(valor, mensaje);
	}

	private void fallar(String mensaje) {
		throw new NegocioException(HttpStatus.BAD_REQUEST, mensaje);
	}

}
