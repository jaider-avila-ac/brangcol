package co.brangcol.reporte.mapper;

import java.util.ArrayList;
import java.util.List;

import org.springframework.stereotype.Component;

import co.brangcol.reporte.dto.ColumnaResponse;
import co.brangcol.reporte.dto.EstadoFinancieroResponse;
import co.brangcol.reporte.dto.GastoCategoriaResponse;
import co.brangcol.reporte.dto.ProductoVendidoResponse;
import co.brangcol.reporte.dto.PuntoMesResponse;
import co.brangcol.reporte.dto.PuntoSemanaResponse;
import co.brangcol.reporte.dto.ReporteDisponibleResponse;
import co.brangcol.reporte.dto.TablaResponse;
import co.brangcol.reporte.dto.TableroResponse;
import co.brangcol.reporte.model.Columna;
import co.brangcol.reporte.model.DefinicionReporte;
import co.brangcol.reporte.model.EstadoFinanciero;
import co.brangcol.reporte.model.GastoCategoria;
import co.brangcol.reporte.model.ProductoVendido;
import co.brangcol.reporte.model.PuntoMes;
import co.brangcol.reporte.model.PuntoSemana;
import co.brangcol.reporte.model.Tabla;
import co.brangcol.reporte.model.Tablero;

@Component
public class ReporteMapper {

	public List<ReporteDisponibleResponse> aDisponibles(List<DefinicionReporte> definiciones) {
		List<ReporteDisponibleResponse> respuestas = new ArrayList<>();
		for (DefinicionReporte d : definiciones) {
			respuestas.add(new ReporteDisponibleResponse(d.nombre(), d.titulo(), d.descripcion(), d.grupo(), d.conFechas()));
		}
		return respuestas;
	}

	public TablaResponse aTabla(Tabla t) {
		List<ColumnaResponse> columnas = new ArrayList<>();
		for (Columna c : t.columnas()) {
			columnas.add(new ColumnaResponse(c.clave(), c.titulo(), c.tipo()));
		}
		return new TablaResponse(t.nombre(), t.titulo(), t.subtitulo(), t.desde(), t.hasta(), columnas, t.filas(),
				t.totales(), t.totalFilas(), t.pagina(), t.totalPaginas());
	}

	public TableroResponse aTablero(Tablero t) {
		EstadoFinanciero e = t.estado();
		List<PuntoSemanaResponse> semanas = new ArrayList<>();
		for (PuntoSemana s : t.semanas()) {
			semanas.add(new PuntoSemanaResponse(s.semana(), s.total(), s.documentos()));
		}
		List<PuntoMesResponse> meses = new ArrayList<>();
		for (PuntoMes m : t.meses()) {
			meses.add(new PuntoMesResponse(m.mes(), m.ventas(), m.gastos()));
		}
		List<GastoCategoriaResponse> gastos = new ArrayList<>();
		for (GastoCategoria g : t.gastos()) {
			gastos.add(new GastoCategoriaResponse(g.categoria(), g.total()));
		}
		List<ProductoVendidoResponse> productos = new ArrayList<>();
		for (ProductoVendido p : t.productos()) {
			productos.add(new ProductoVendidoResponse(p.producto(), p.unidad(), p.cantidad(), p.ventas()));
		}
		return new TableroResponse(t.vendidoHoy(), t.ventasHoy(), t.facturadoMes(), t.cobradoMes(), t.gastadoMes(), t.desperdicioMes(),
				new EstadoFinancieroResponse(e.dinero(), e.nosDeben(), e.vencido(), e.debemos(), e.inventario(),
						e.anticiposClientes(), e.porAgotarse()),
				semanas, meses, gastos, productos);
	}

}
