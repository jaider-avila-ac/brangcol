package co.brangcol.ventas.service.impl;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import co.brangcol.ventas.model.NuevaNota;
import co.brangcol.ventas.model.Venta;
import co.brangcol.ventas.repository.NotaRepository;
import co.brangcol.ventas.service.NotaService;
import co.brangcol.ventas.service.VentaConsultaService;

@Service
public class NotaServiceImpl implements NotaService {

	private final NotaRepository notaRepository;

	private final VentaConsultaService consultaService;

	private final NotaJson notaJson;

	public NotaServiceImpl(NotaRepository notaRepository, VentaConsultaService consultaService, NotaJson notaJson) {
		this.notaRepository = notaRepository;
		this.consultaService = consultaService;
		this.notaJson = notaJson;
	}

	@Override
	@Transactional
	public Venta registrar(String factura, NuevaNota nota) {
		notaRepository.registrar(notaJson.nota(factura, nota));
		return consultaService.obtener(factura);
	}

}
