package co.brangcol.inventario.service.impl;

import java.time.LocalDate;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.regex.Pattern;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import co.brangcol.inventario.model.Desperdicio;
import co.brangcol.inventario.model.NuevoDesperdicio;
import co.brangcol.inventario.repository.DesperdicioRepository;
import co.brangcol.inventario.service.DesperdicioService;
import co.brangcol.shared.error.NegocioException;
import co.brangcol.shared.numero.Numeros;
import tools.jackson.databind.json.JsonMapper;

@Service
public class DesperdicioServiceImpl implements DesperdicioService {

	private static final Pattern CODIGO = Pattern.compile("^[A-Za-z0-9]{12,16}$");

	private static final Pattern UNIDAD = Pattern.compile("^[A-Za-z0-9]{1,4}$");

	private static final Set<String> CAUSAS = Set.of("USO", "MERMA", "DESPERDICIO");

	private static final int MAXIMO_DIAS = 400;

	private final DesperdicioRepository desperdicioRepository;

	private final JsonMapper jsonMapper;

	public DesperdicioServiceImpl(DesperdicioRepository desperdicioRepository, JsonMapper jsonMapper) {
		this.desperdicioRepository = desperdicioRepository;
		this.jsonMapper = jsonMapper;
	}

	@Override
	@Transactional(readOnly = true)
	public List<Desperdicio> listar(LocalDate desde, LocalDate hasta) {
		LocalDate fin = hasta == null ? LocalDate.now() : hasta;
		LocalDate inicio = desde == null ? fin.withDayOfMonth(1) : desde;
		if (inicio.isAfter(fin) || inicio.plusDays(MAXIMO_DIAS).isBefore(fin)) {
			fallar("Elija un periodo de hasta " + MAXIMO_DIAS + " días");
		}
		return desperdicioRepository.listar(inicio, fin);
	}

	@Override
	@Transactional
	public Desperdicio registrar(NuevoDesperdicio d) {
		if (d.item() == null || !CODIGO.matcher(d.item()).matches()) {
			fallar("Elija el material");
		}
		Numeros.mayorQueCero(d.cantidad(), "Escriba la cantidad");
		if (d.en() != null && !d.en().isBlank() && !UNIDAD.matcher(d.en()).matches()) {
			fallar("La unidad no es válida");
		}
		if (d.motivo() != null && d.motivo().length() > 300) {
			fallar("El motivo admite hasta 300 caracteres");
		}
		String causa = d.causa() == null ? null : d.causa().toUpperCase();
		if (causa != null && !CAUSAS.contains(causa)) {
			fallar("El tipo no es válido");
		}
		Map<String, Object> json = new LinkedHashMap<>();
		json.put("item", d.item());
		json.put("cantidad", d.cantidad());
		json.put("en", d.en());
		json.put("bodega", opcional(d.bodega(), "La bodega no es válida"));
		json.put("motivo", d.motivo());
		json.put("causa", causa);
		json.put("venta", opcional(d.venta(), "La venta no es válida"));
		json.put("linea", d.linea());
		json.put("fecha", d.fecha() == null ? null : d.fecha().toString());
		return desperdicioRepository.obtener(desperdicioRepository.registrar(jsonMapper.writeValueAsString(json)));
	}

	@Override
	@Transactional
	public Desperdicio anular(String codigo, String motivo) {
		desperdicioRepository.anular(codigo, motivo);
		return desperdicioRepository.obtener(codigo);
	}

	private String opcional(String codigo, String mensaje) {
		if (codigo == null || codigo.isBlank()) {
			return null;
		}
		if (!CODIGO.matcher(codigo).matches()) {
			fallar(mensaje);
		}
		return codigo;
	}

	private void fallar(String mensaje) {
		throw new NegocioException(HttpStatus.BAD_REQUEST, mensaje);
	}

}
