package co.brangcol.producto.service.impl;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import co.brangcol.producto.model.MedidaProducto;
import co.brangcol.producto.repository.MedidaProductoRepository;
import co.brangcol.producto.service.MedidaProductoService;
import co.brangcol.shared.error.NegocioException;
import co.brangcol.shared.numero.Numeros;

@Service
public class MedidaProductoServiceImpl implements MedidaProductoService {

	private static final Set<String> FORMAS = Set.of("UNIDAD", "AREA");

	private static final int MAXIMO_FACTORES = 12;

	private static final BigDecimal MAXIMO_FACTOR = new BigDecimal("100");

	private final MedidaProductoRepository medidaRepository;

	public MedidaProductoServiceImpl(MedidaProductoRepository medidaRepository) {
		this.medidaRepository = medidaRepository;
	}

	@Override
	@Transactional(readOnly = true)
	public MedidaProducto obtener(String codigo) {
		MedidaProducto medida = medidaRepository.obtener(codigo);
		if (medida == null) {
			throw new NegocioException(HttpStatus.NOT_FOUND, "Producto no encontrado");
		}
		return medida;
	}

	@Override
	@Transactional
	public MedidaProducto guardar(String codigo, MedidaProducto m) {
		if (m.formaCobro() == null || !FORMAS.contains(m.formaCobro())) {
			fallar("Elija cómo se cobra el producto");
		}
		BigDecimal ancho = null;
		BigDecimal valor = null;
		BigDecimal minimo = null;
		List<BigDecimal> factoresPrecio = List.of();
		if ("AREA".equals(m.formaCobro())) {
			Numeros.ceroOMas(m.valorCm2(), "Escriba el valor del centímetro cuadrado");
			Numeros.mayorQueCeroOpcional(m.anchoFijo(), "El ancho fijo debe ser mayor que cero");
			if (m.anchoFijo() != null) {
				if (!"MTR".equals(medidaRepository.unidad(codigo))) {
					fallar("Un material de ancho fijo se mide en metros de largo: cambie su unidad a metro");
				}
			}
			ancho = m.anchoFijo();
			valor = m.valorCm2();
			minimo = Numeros.ceroOMasOpcional(m.valorCm2Minimo(), "El valor mínimo del centímetro cuadrado no puede ser negativo");
			factoresPrecio = limpiar(m.factoresPrecio());
		}
		if (medidaRepository.guardar(codigo, new MedidaProducto(m.formaCobro(), ancho, valor, minimo, factoresPrecio, null)) == 0) {
			throw new NegocioException(HttpStatus.NOT_FOUND, "Producto no encontrado");
		}
		return medidaRepository.obtener(codigo);
	}

	// Sin repetidos y en orden; vacia si no usa factores de precio
	private List<BigDecimal> limpiar(List<BigDecimal> factoresPrecio) {
		List<BigDecimal> ordenados = new ArrayList<>();
		if (factoresPrecio == null) {
			return ordenados;
		}
		if (factoresPrecio.size() > MAXIMO_FACTORES) {
			fallar("Hasta " + MAXIMO_FACTORES + " factores de precio");
		}
		for (BigDecimal m : factoresPrecio) {
			if (m == null || m.signum() <= 0 || m.compareTo(MAXIMO_FACTOR) > 0) {
				fallar("Cada factor de precio va de 0 a 100");
			}
			BigDecimal limpio = m.stripTrailingZeros();
			if (ordenados.stream().noneMatch(x -> x.compareTo(limpio) == 0)) {
				ordenados.add(limpio);
			}
		}
		ordenados.sort(null);
		return ordenados;
	}

	private void fallar(String mensaje) {
		throw new NegocioException(HttpStatus.BAD_REQUEST, mensaje);
	}

}
