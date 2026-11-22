package co.brangcol.empresa.repository;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import co.brangcol.empresa.model.ConfiguracionDocumentos;
import co.brangcol.empresa.model.PlantillaDocumentos;

// Lo que necesita un documento impreso: datos de la empresa, logo, membrete y diseno
@Repository
public class DocumentosRepository {

	private final JdbcTemplate jdbc;

	public DocumentosRepository(JdbcTemplate jdbc) {
		this.jdbc = jdbc;
	}

	public PlantillaDocumentos plantilla() {
		return jdbc.queryForObject("""
				select e.razon_social, e.nombre_comercial,
				       td.abreviatura || ' ' || e.numero_documento || coalesce('-' || e.dv, '') as documento,
				       e.direccion, m.nombre as municipio, e.telefono, e.correo,
				       (select codigo from transversal.archivo where entidad = 'EMPRESA_LOGO' and entidad_id = e.id and eliminado_en is null) as logo,
				       (select codigo from transversal.archivo where entidad = 'EMPRESA_MEMBRETE_ENCABEZADO' and entidad_id = e.id and eliminado_en is null) as encabezado,
				       (select codigo from transversal.archivo where entidad = 'EMPRESA_MEMBRETE_PIE' and entidad_id = e.id and eliminado_en is null) as pie,
				       c.documento_diseno, c.documento_mensaje, c.impresion_venta_rapida, c.impresion_factura
				from plataforma.empresa e
				join plataforma.empresa_configuracion c on c.empresa_id = e.id
				left join parametro.tipo_documento_identidad td on td.id = e.tipo_documento_id
				left join parametro.municipio m on m.id = e.municipio_id
				where e.id = nucleo.empresa_actual()
				""", (rs, n) -> new PlantillaDocumentos(rs.getString("razon_social"), rs.getString("nombre_comercial"),
				rs.getString("documento"), rs.getString("direccion"), rs.getString("municipio"), rs.getString("telefono"),
				rs.getString("correo"), rs.getString("logo"), rs.getString("encabezado"), rs.getString("pie"),
				new ConfiguracionDocumentos(rs.getString("documento_diseno"), rs.getString("documento_mensaje"),
						rs.getString("impresion_venta_rapida"), rs.getString("impresion_factura"))));
	}

	public void actualizar(ConfiguracionDocumentos c) {
		jdbc.update("""
				update plataforma.empresa_configuracion
				set documento_diseno = ?, documento_mensaje = ?, impresion_venta_rapida = ?, impresion_factura = ?
				""", c.diseno(), c.mensaje(), c.impresionVentaRapida(), c.impresionFactura());
	}

}
