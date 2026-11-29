package co.brangcol.compras.service.impl;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import co.brangcol.compras.model.SugerenciaReposicion;
import co.brangcol.compras.repository.ReposicionRepository;
import co.brangcol.compras.service.ReposicionService;
import co.brangcol.shared.permiso.VerificadorPermisos;

// Lo que esta en el minimo o por debajo, con lo que falta para llegar al maximo
@Service
public class ReposicionServiceImpl implements ReposicionService {

	private final ReposicionRepository reposicionRepository;

	private final VerificadorPermisos permisos;

	public ReposicionServiceImpl(ReposicionRepository reposicionRepository, VerificadorPermisos permisos) {
		this.reposicionRepository = reposicionRepository;
		this.permisos = permisos;
	}

	@Override
	@Transactional(readOnly = true)
	public List<SugerenciaReposicion> sugerencias() {
		permisos.exigir("compras:compra:consultar");
		return reposicionRepository.sugerencias();
	}

}
