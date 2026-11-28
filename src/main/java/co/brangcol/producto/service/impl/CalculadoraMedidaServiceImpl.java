package co.brangcol.producto.service.impl;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.regex.Pattern;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import co.brangcol.producto.model.CalculoMedida;
import co.brangcol.producto.repository.MedidaProductoRepository;
import co.brangcol.producto.service.CalculadoraMedidaService;
import co.brangcol.shared.error.NegocioException;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.json.JsonMapper;

// Medidas cobradas y precios de una pieza: lo calcula la base de datos para que venta y pantalla den lo mismo
@Service
public class CalculadoraMedidaServiceImpl implements CalculadoraMedidaService {

	private static final Pattern CODIGO = Pattern.compile("^[A-Za-z0-9]{12,16}$");

	private final MedidaProductoRepository medidaRepository;

	private final JsonMapper jsonMapper;

	public CalculadoraMedidaServiceImpl(MedidaProductoRepository medidaRepository, JsonMapper jsonMapper) {
		this.medidaRepository = medidaRepository;
		this.jsonMapper = jsonMapper;
	}

	@Override
	@Transactional(readOnly = true)
	public JsonNode calcular(CalculoMedida c) {
		if (c.item() == null || !CODIGO.matcher(c.item()).matches()) {
			fallar("Elija el producto");
		}
		if (c.acabado() != null && !c.acabado().isBlank() && !CODIGO.matcher(c.acabado()).matches()) {
			fallar("El acabado no es válido");
		}
		Map<String, Object> json = new LinkedHashMap<>();
		json.put("item", c.item());
		json.put("ancho", c.ancho());
		json.put("alto", c.alto());
		json.put("acabado", c.acabado() == null || c.acabado().isBlank() ? null : c.acabado());
		json.put("valorCm2", c.valorCm2());
		return jsonMapper.readTree(medidaRepository.calcular(jsonMapper.writeValueAsString(json)));
	}

	private void fallar(String mensaje) {
		throw new NegocioException(HttpStatus.BAD_REQUEST, mensaje);
	}

}
