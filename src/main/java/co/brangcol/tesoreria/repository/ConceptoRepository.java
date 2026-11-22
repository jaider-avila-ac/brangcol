package co.brangcol.tesoreria.repository;

import java.util.List;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import co.brangcol.tesoreria.model.Concepto;
import co.brangcol.tesoreria.model.DatosConcepto;

@Repository
public class ConceptoRepository {

	private final JdbcTemplate jdbc;

	public ConceptoRepository(JdbcTemplate jdbc) {
		this.jdbc = jdbc;
	}

	// Primero las categorias con sus conceptos debajo; los del sistema al final
	public List<Concepto> listar() {
		return jdbc.query("""
				select c.codigo, c.nombre, c.tipo, p.codigo as padre, p.nombre as padre_nombre, c.es_agrupador,
				       cc.codigo_cuenta, cc.nombre as cuenta_nombre, c.clave_sistema is not null as sistema, c.activo
				from tesoreria.concepto c
				left join tesoreria.concepto p on p.empresa_id = c.empresa_id and p.id = c.padre_id
				left join contabilidad.cuenta cc on cc.empresa_id = c.empresa_id and cc.id = c.cuenta_contable_id
				where c.tipo <> 'NEUTRO'
				order by c.tipo desc, c.clave_sistema is not null, coalesce(p.nombre, c.nombre), c.padre_id is not null, c.nombre
				""", (rs, n) -> new Concepto(rs.getString("codigo"), rs.getString("nombre"), rs.getString("tipo"),
				rs.getString("padre"), rs.getString("padre_nombre"), rs.getBoolean("es_agrupador"),
				rs.getString("codigo_cuenta"), rs.getString("cuenta_nombre"), rs.getBoolean("sistema"),
				rs.getBoolean("activo")));
	}

	public void crear(DatosConcepto d) {
		jdbc.update("""
				insert into tesoreria.concepto (nombre, tipo, padre_id, es_agrupador, cuenta_contable_id)
				values (?, ?, (select id from tesoreria.concepto where codigo = ?::varchar), ?,
				        (select id from contabilidad.cuenta where codigo_cuenta = ?::varchar and acepta_movimiento))
				""", d.nombre(), d.tipo(), d.padre(), d.esAgrupador(), d.cuentaContable());
	}

	public int actualizar(String codigo, DatosConcepto d) {
		return jdbc.update("""
				update tesoreria.concepto
				set nombre = ?, activo = ?,
				    cuenta_contable_id = (select id from contabilidad.cuenta where codigo_cuenta = ?::varchar and acepta_movimiento)
				where codigo = ?
				""", d.nombre(), d.activo(), d.cuentaContable(), codigo);
	}

}
