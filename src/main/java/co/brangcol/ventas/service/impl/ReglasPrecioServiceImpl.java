package co.brangcol.ventas.service.impl;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import co.brangcol.ventas.model.ReglasPrecio;
import co.brangcol.ventas.repository.ReglasPrecioRepository;
import co.brangcol.ventas.service.ReglasPrecioService;

@Service
public class ReglasPrecioServiceImpl implements ReglasPrecioService {

	private final ReglasPrecioRepository reglasRepository;

	public ReglasPrecioServiceImpl(ReglasPrecioRepository reglasRepository) {
		this.reglasRepository = reglasRepository;
	}

	@Override
	@Transactional(readOnly = true)
	public ReglasPrecio obtener() {
		return reglasRepository.obtener();
	}

}
