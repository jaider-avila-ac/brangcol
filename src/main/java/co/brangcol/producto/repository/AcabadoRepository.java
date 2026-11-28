package co.brangcol.producto.repository;

import java.util.List;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import co.brangcol.producto.model.Acabado;
import co.brangcol.producto.model.DatosAcabado;

@Repository
public class AcabadoRepository {

	private final JdbcTemplate jdbc;

	public AcabadoRepository(JdbcTemplate jdbc) {
		this.jdbc = jdbc;
	}

	public List<Acabado> listar() {
		return jdbc.query("""
				select a.codigo, a.nombre, a.valor_cm2, i.codigo as material, i.nombre as material_nombre, a.activo
				from producto.acabado a
				left join producto.item i on i.empresa_id = a.empresa_id and i.id = a.material_item_id
				order by a.activo desc, a.nombre
				""", (rs, n) -> new Acabado(rs.getString("codigo"), rs.getString("nombre"), rs.getBigDecimal("valor_cm2"),
				rs.getString("material"), rs.getString("material_nombre"), rs.getBoolean("activo")));
	}

	public boolean existeNombre(String nombre, String excepto) {
		return Boolean.TRUE.equals(jdbc.queryForObject("""
				select exists (select 1 from producto.acabado where lower(nombre) = lower(?) and codigo is distinct from ?)
				""", Boolean.class, nombre, excepto));
	}

	public boolean existeMaterial(String codigo) {
		return Boolean.TRUE.equals(jdbc.queryForObject(
				"select exists (select 1 from producto.item where codigo = ? and maneja_inventario)", Boolean.class,
				codigo));
	}

	public String crear(DatosAcabado d) {
		return jdbc.queryForObject("""
				insert into producto.acabado (nombre, valor_cm2, material_item_id, activo)
				values (?, ?, (select id from producto.item where codigo = ?), ?)
				returning codigo
				""", String.class, d.nombre(), d.valorCm2(), d.material(), d.activo());
	}

	public int actualizar(String codigo, DatosAcabado d) {
		return jdbc.update("""
				update producto.acabado
				set nombre = ?, valor_cm2 = ?, material_item_id = (select id from producto.item where codigo = ?), activo = ?
				where codigo = ?
				""", d.nombre(), d.valorCm2(), d.material(), d.activo(), codigo);
	}

}
