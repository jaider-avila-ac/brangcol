package co.brangcol.parametro.service.impl;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import co.brangcol.parametro.model.MedioDian;
import co.brangcol.parametro.repository.MedioDianRepository;
import co.brangcol.parametro.service.MedioDianService;

@Service
public class MedioDianServiceImpl implements MedioDianService {

	private final MedioDianRepository medioDianRepository;

	public MedioDianServiceImpl(MedioDianRepository medioDianRepository) {
		this.medioDianRepository = medioDianRepository;
	}

	@Override
	@Transactional(readOnly = true)
	public List<MedioDian> listar() {
		return medioDianRepository.listar();
	}

}
