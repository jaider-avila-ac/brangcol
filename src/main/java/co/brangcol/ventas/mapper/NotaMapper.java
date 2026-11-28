package co.brangcol.ventas.mapper;

import java.util.ArrayList;
import java.util.List;

import org.springframework.stereotype.Component;

import co.brangcol.ventas.dto.LineaNotaRequest;
import co.brangcol.ventas.dto.NotaRequest;
import co.brangcol.ventas.model.NuevaLineaNota;
import co.brangcol.ventas.model.NuevaNota;

@Component
public class NotaMapper {

	public NuevaNota aNueva(NotaRequest r) {
		List<NuevaLineaNota> lineas = null;
		if (r.lineas() != null) {
			lineas = new ArrayList<>();
			for (LineaNotaRequest l : r.lineas()) {
				lineas.add(new NuevaLineaNota(l.facturaLinea(), l.cantidad(), l.precio(), l.descripcion(), l.valor(),
						l.impuesto()));
			}
		}
		return new NuevaNota(r.tipo(), r.concepto(), r.motivo(), Boolean.TRUE.equals(r.devuelveInventario()), lineas);
	}

}
