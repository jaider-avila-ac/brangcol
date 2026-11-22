package co.brangcol.producto.service.impl;

import java.math.BigDecimal;
import java.util.regex.Pattern;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import co.brangcol.producto.model.ExistenciaInicial;
import co.brangcol.producto.repository.ExistenciaInicialRepository;
import co.brangcol.producto.service.ExistenciaInicialService;
import co.brangcol.shared.error.NegocioException;

@Service
public class ExistenciaInicialServiceImpl implements ExistenciaInicialService {

	private static final Pattern CODIGO = Pattern.compile("^[A-Za-z0-9]{12,16}$");

	private static final Pattern UNIDAD = Pattern.compile("^[A-Za-z0-9]{1,4}$");

	private final ExistenciaInicialRepository existenciaInicialRepository;

	public ExistenciaInicialServiceImpl(ExistenciaInicialRepository existenciaInicialRepository) {
		this.existenciaInicialRepository = existenciaInicialRepository;
	}

	@Override
	@Transactional
	public void registrar(String itemCodigo, ExistenciaInicial inicial) {
		if (inicial.bodega() == null || !CODIGO.matcher(inicial.bodega()).matches()) {
			fallar("Elija la bodega donde están las unidades");
		}
		if (inicial.cantidad() == null || inicial.cantidad().compareTo(BigDecimal.ZERO) <= 0) {
			fallar("La cantidad inicial debe ser mayor que cero");
		}
		if (inicial.costo() != null && inicial.costo().compareTo(BigDecimal.ZERO) < 0) {
			fallar("El costo no puede ser negativo");
		}
		if (inicial.presentacion() != null && !UNIDAD.matcher(inicial.presentacion()).matches()) {
			fallar("La presentación no es válida");
		}
		StringBuilder json = new StringBuilder("{\"item\":\"").append(itemCodigo)
			.append("\",\"sentido\":\"ENTRADA\",\"cantidad\":").append(inicial.cantidad().toPlainString());
		if (inicial.presentacion() != null) {
			json.append(",\"presentacion\":\"").append(inicial.presentacion()).append('"');
		}
		if (inicial.costo() != null) {
			json.append(",\"costo\":").append(inicial.costo().toPlainString());
		}
		existenciaInicialRepository.registrar(inicial.bodega(), json.append('}').toString());
	}

	private void fallar(String mensaje) {
		throw new NegocioException(HttpStatus.BAD_REQUEST, mensaje);
	}

}
