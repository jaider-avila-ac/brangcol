package co.brangcol.contabilidad.service.impl;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import co.brangcol.contabilidad.model.CuentaContable;
import co.brangcol.contabilidad.repository.CuentaContableRepository;
import co.brangcol.contabilidad.service.CuentaContableService;

@Service
public class CuentaContableServiceImpl implements CuentaContableService {

	private final CuentaContableRepository cuentaContableRepository;

	public CuentaContableServiceImpl(CuentaContableRepository cuentaContableRepository) {
		this.cuentaContableRepository = cuentaContableRepository;
	}

	@Override
	@Transactional(readOnly = true)
	public List<CuentaContable> buscar(String texto) {
		return cuentaContableRepository.buscar(texto == null ? "" : texto.trim());
	}

}
