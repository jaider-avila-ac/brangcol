package co.brangcol.cartera.service.impl;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import co.brangcol.cartera.repository.AvisoCobroRepository;
import co.brangcol.cartera.service.AvisoCobroService;

// Facturas que llevan mas de 30 dias sin pagos: avisa en la campana una vez cada 30 dias
@Service
public class AvisoCobroServiceImpl implements AvisoCobroService {

	private final AvisoCobroRepository avisoCobroRepository;

	public AvisoCobroServiceImpl(AvisoCobroRepository avisoCobroRepository) {
		this.avisoCobroRepository = avisoCobroRepository;
	}

	@Override
	@Transactional
	public int revisar() {
		return avisoCobroRepository.revisar();
	}

}
