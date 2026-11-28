package co.brangcol.producto.service.impl;

import java.util.List;
import java.util.regex.Pattern;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import co.brangcol.producto.model.Acabado;
import co.brangcol.producto.model.DatosAcabado;
import co.brangcol.producto.repository.AcabadoRepository;
import co.brangcol.producto.service.AcabadoService;
import co.brangcol.shared.error.NegocioException;

@Service
public class AcabadoServiceImpl implements AcabadoService {

	private static final Pattern CODIGO = Pattern.compile("^[A-Za-z0-9]{12,16}$");

	private static final int MAXIMO_NOMBRE = 60;

	private final AcabadoRepository acabadoRepository;

	public AcabadoServiceImpl(AcabadoRepository acabadoRepository) {
		this.acabadoRepository = acabadoRepository;
	}

	@Override
	@Transactional(readOnly = true)
	public List<Acabado> listar() {
		return acabadoRepository.listar();
	}

	@Override
	@Transactional
	public List<Acabado> crear(DatosAcabado datos) {
		acabadoRepository.crear(validar(datos, null));
		return acabadoRepository.listar();
	}

	@Override
	@Transactional
	public List<Acabado> actualizar(String codigo, DatosAcabado datos) {
		if (acabadoRepository.actualizar(codigo, validar(datos, codigo)) == 0) {
			throw new NegocioException(HttpStatus.NOT_FOUND, "Acabado no encontrado");
		}
		return acabadoRepository.listar();
	}

	private DatosAcabado validar(DatosAcabado d, String codigo) {
		String nombre = d.nombre() == null ? "" : d.nombre().trim();
		if (nombre.isEmpty() || nombre.length() > MAXIMO_NOMBRE) {
			fallar("Escriba el nombre del acabado (hasta " + MAXIMO_NOMBRE + " letras)");
		}
		if (acabadoRepository.existeNombre(nombre, codigo)) {
			throw new NegocioException(HttpStatus.CONFLICT, "Ya existe el acabado " + nombre);
		}
		if (d.valorCm2() == null || d.valorCm2().signum() < 0) {
			fallar("Escriba el valor del centímetro cuadrado del acabado (puede ser 0)");
		}
		String material = d.material() == null || d.material().isBlank() ? null : d.material();
		if (material != null && (!CODIGO.matcher(material).matches() || !acabadoRepository.existeMaterial(material))) {
			fallar("El material del acabado debe ser un producto con inventario");
		}
		return new DatosAcabado(nombre, d.valorCm2(), material, d.activo());
	}

	private void fallar(String mensaje) {
		throw new NegocioException(HttpStatus.BAD_REQUEST, mensaje);
	}

}
