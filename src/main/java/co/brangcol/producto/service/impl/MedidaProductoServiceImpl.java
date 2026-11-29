package co.brangcol.producto.service.impl;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import co.brangcol.producto.model.MedidaFija;
import co.brangcol.producto.model.MedidaProducto;
import co.brangcol.producto.repository.MedidaProductoRepository;
import co.brangcol.producto.service.MedidaProductoService;
import co.brangcol.shared.error.NegocioException;

@Service
public class MedidaProductoServiceImpl implements MedidaProductoService {

	private static final Set<String> FORMAS = Set.of("UNIDAD", "AREA", "MEDIDA_FIJA");

	private static final int MAXIMO_MEDIDAS = 50;

	private static final int MAXIMO_MULTIPLICADORES = 12;

	private static final BigDecimal MAXIMO_MULTIPLICADOR = new BigDecimal("100");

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
		List<MedidaFija> fijas = new ArrayList<>();
		BigDecimal ancho = null;
		BigDecimal valor = null;
		boolean multiplicadores = false;
		if ("AREA".equals(m.formaCobro())) {
			if (m.valorCm2() == null || m.valorCm2().signum() < 0) {
				fallar("Escriba el valor del centímetro cuadrado");
			}
			if (m.anchoRollo() != null) {
				if (m.anchoRollo().signum() <= 0) {
					fallar("El ancho del rollo debe ser mayor que cero");
				}
				if (!"MTR".equals(medidaRepository.unidad(codigo))) {
					fallar("Un material en rollo maneja su inventario en metros: cambie su unidad a metro");
				}
			}
			ancho = m.anchoRollo();
			valor = m.valorCm2();
			multiplicadores = m.usaMultiplicadores();
		}
		if ("MEDIDA_FIJA".equals(m.formaCobro())) {
			fijas = validarFijas(m.medidasFijas());
		}
		if (medidaRepository.guardar(codigo, new MedidaProducto(m.formaCobro(), ancho, valor, multiplicadores, fijas, null)) == 0) {
			throw new NegocioException(HttpStatus.NOT_FOUND, "Producto no encontrado");
		}
		return medidaRepository.obtener(codigo);
	}

	@Override
	@Transactional(readOnly = true)
	public List<BigDecimal> multiplicadores() {
		return medidaRepository.multiplicadores();
	}

	@Override
	@Transactional
	public List<BigDecimal> guardarMultiplicadores(List<BigDecimal> multiplicadores) {
		if (multiplicadores == null || multiplicadores.isEmpty()) {
			fallar("Escriba al menos un multiplicador");
		}
		if (multiplicadores.size() > MAXIMO_MULTIPLICADORES) {
			fallar("Hasta " + MAXIMO_MULTIPLICADORES + " multiplicadores");
		}
		List<BigDecimal> ordenados = new ArrayList<>();
		for (BigDecimal m : multiplicadores) {
			if (m == null || m.signum() <= 0 || m.compareTo(MAXIMO_MULTIPLICADOR) > 0) {
				fallar("Cada multiplicador va de 0 a 100");
			}
			BigDecimal limpio = m.stripTrailingZeros();
			if (ordenados.stream().noneMatch(x -> x.compareTo(limpio) == 0)) {
				ordenados.add(limpio);
			}
		}
		ordenados.sort(null);
		medidaRepository.guardarMultiplicadores(ordenados);
		return medidaRepository.multiplicadores();
	}

	private List<MedidaFija> validarFijas(List<MedidaFija> fijas) {
		if (fijas == null || fijas.isEmpty()) {
			fallar("Agregue al menos un tamaño con su precio");
		}
		if (fijas.size() > MAXIMO_MEDIDAS) {
			fallar("Hasta " + MAXIMO_MEDIDAS + " tamaños por producto");
		}
		Set<String> vistas = new HashSet<>();
		for (MedidaFija f : fijas) {
			if (f.ancho() == null || f.alto() == null || f.ancho().signum() <= 0 || f.alto().signum() <= 0) {
				fallar("Cada tamaño lleva ancho y alto mayores que cero");
			}
			if (f.precio() == null || f.precio().signum() < 0) {
				fallar("Cada tamaño lleva su precio");
			}
			String clave = f.ancho().stripTrailingZeros().toPlainString() + "x" + f.alto().stripTrailingZeros().toPlainString();
			if (!vistas.add(clave)) {
				fallar("El tamaño " + clave + " está repetido");
			}
		}
		return fijas;
	}

	private void fallar(String mensaje) {
		throw new NegocioException(HttpStatus.BAD_REQUEST, mensaje);
	}

}
