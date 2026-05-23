package datos;

import modelo.Servicio;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

/**
 * Clase de acceso a datos para la entidad Servicio.
 * Capa: Datos (MD).
 * Gestiona las operaciones CRUD sobre la tabla servicio en PostgreSQL,
 * incluyendo validación de nombres duplicados y verificación de dependencias
 * antes de permitir la eliminación.
 *
 * @author Alejandro Flores
 */
public class ServicioMD {

    /**
     * Constructor vacío requerido para instanciar la clase desde otras capas.
     */
    public ServicioMD() {}

    /**
     * Inserta un nuevo servicio en la base de datos.
     * Antes de insertar verifica que no exista otro servicio activo
     * con el mismo nombre para evitar duplicados.
     *
     * @param servicio objeto Servicio con los datos a persistir
     * @return true si la inserción fue exitosa, false si hubo error o nombre duplicado
     */
    public boolean insertar(Servicio servicio) {
        if (existeNombre(servicio)) {
            System.out.println("[ServicioMD] Ya existe un servicio activo con ese nombre.");
            return false;
        }
        String sql = "INSERT INTO servicio (nombre, estado) VALUES (?, ?)";
        try {
            PreparedStatement ps = Conexion.getConexion().prepareStatement(sql);
            ps.setString(1, servicio.getNombre());
            ps.setBoolean(2, servicio.getEstado());
            ps.executeUpdate();
            return true;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    /**
     * Modifica un servicio existente identificándolo por su idServicio.
     * Verifica que el nuevo nombre no coincida con el de otro servicio activo.
     *
     * @param servicio objeto Servicio con los datos actualizados (debe incluir idServicio)
     * @return true si la modificación fue exitosa, false en caso contrario
     */
    public boolean modificar(Servicio servicio) {
        if (existeNombreExcluyendo(servicio)) {
            System.out.println("[ServicioMD] Ya existe otro servicio activo con ese nombre.");
            return false;
        }
        String sql = "UPDATE servicio SET nombre = ?, estado = ? WHERE id_servicio = ?";
        try {
            PreparedStatement ps = Conexion.getConexion().prepareStatement(sql);
            ps.setString(1, servicio.getNombre());
            ps.setBoolean(2, servicio.getEstado());
            ps.setInt(3, servicio.getIdServicio());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    /**
     * Realiza la eliminación lógica de un servicio marcándolo como inactivo
     * (estado = false). El registro permanece en la base de datos para
     * mantener la integridad referencial con los pagos existentes.
     *
     * @param servicio objeto Servicio a desactivar (debe incluir idServicio)
     * @return true si la operación fue exitosa, false en caso contrario
     */
    public boolean borrar(Servicio servicio) {
        String sql = "UPDATE servicio SET estado = false WHERE id_servicio = ?";
        try {
            PreparedStatement ps = Conexion.getConexion().prepareStatement(sql);
            ps.setInt(1, servicio.getIdServicio());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    /**
     * Consulta todos los servicios activos sin aplicar ningún filtro.
     *
     * @return ResultSet con el listado completo de servicios activos
     */
    public ResultSet consultar() {
        String sql = "SELECT id_servicio, nombre, estado "
                   + "FROM servicio WHERE estado = true ORDER BY nombre";
        try {
            PreparedStatement ps = Conexion.getConexion().prepareStatement(sql);
            return ps.executeQuery();
        } catch (SQLException e) {
            e.printStackTrace();
            return null;
        }
    }

    /**
     * Consulta servicios activos filtrando por nombre según el objeto filtro.
     * Si el nombre del filtro está vacío, se devuelve el listado completo.
     *
     * @param filtro objeto Servicio con el nombre a usar como criterio de búsqueda
     * @return ResultSet con los servicios que coincidan con el filtro
     */
    public ResultSet consultar(Servicio filtro) {
        boolean filtroNombre = filtro.getNombre() != null
                               && !filtro.getNombre().trim().isEmpty();

        StringBuilder sql = new StringBuilder(
            "SELECT id_servicio, nombre, estado FROM servicio WHERE estado = true");

        if (filtroNombre) sql.append(" AND nombre LIKE ?");
        sql.append(" ORDER BY nombre");

        try {
            PreparedStatement ps = Conexion.getConexion().prepareStatement(sql.toString());
            if (filtroNombre) ps.setString(1, "%" + filtro.getNombre() + "%");
            return ps.executeQuery();
        } catch (SQLException e) {
            e.printStackTrace();
            return null;
        }
    }

    /**
     * Verifica si un servicio tiene pagos activos asociados en la base de datos.
     * Se utiliza para bloquear la eliminación de servicios con movimientos registrados.
     *
     * @param servicio objeto Servicio con el idServicio a verificar
     * @return true si existen pagos asociados, false en caso contrario
     */
    public boolean verificarMovimientos(Servicio servicio) {
        String sql = "SELECT COUNT(*) FROM pago WHERE id_servicio = ? AND estado = true";
        try {
            PreparedStatement ps = Conexion.getConexion().prepareStatement(sql);
            ps.setInt(1, servicio.getIdServicio());
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                return rs.getInt(1) > 0;
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    /**
     * Devuelve todos los servicios activos para poblar los combos de la vista.
     *
     * @return ResultSet con id_servicio y nombre de servicios activos
     */
    public ResultSet cargarServicios() {
        String sql = "SELECT id_servicio, nombre, estado "
                   + "FROM servicio WHERE estado = true ORDER BY nombre";
        try {
            PreparedStatement ps = Conexion.getConexion().prepareStatement(sql);
            return ps.executeQuery();
        } catch (SQLException e) {
            e.printStackTrace();
            return null;
        }
    }

    /**
     * Versión que devuelve una lista de objetos `Servicio` en lugar de ResultSet.
     *
     * @return List<Servicio> con los servicios activos
     */
    public java.util.List<modelo.Servicio> cargarServiciosList() {
        java.util.List<modelo.Servicio> lista = new java.util.ArrayList<>();
        ResultSet rs = cargarServicios();
        try {
            if (rs != null) {
                while (rs.next()) {
                    modelo.Servicio s = new modelo.Servicio();
                    s.setIdServicio(rs.getInt("id_servicio"));
                    s.setNombre(rs.getString("nombre"));
                    lista.add(s);
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return lista;
    }

    // -------------------------------------------------------------------------
    // Métodos privados de apoyo interno
    // -------------------------------------------------------------------------

    /**
     * Verifica si ya existe un servicio activo con el mismo nombre.
     * Se usa antes de insertar para prevenir duplicados.
     *
     * @param servicio objeto Servicio con el nombre a verificar
     * @return true si el nombre ya está registrado en otro servicio activo
     */
    private boolean existeNombre(Servicio servicio) {
        String sql = "SELECT COUNT(*) FROM servicio "
                   + "WHERE LOWER(nombre) = ? AND estado = true";
        try {
            PreparedStatement ps = Conexion.getConexion().prepareStatement(sql);
            ps.setString(1, servicio.getNombre().toLowerCase());
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                return rs.getInt(1) > 0;
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    /**
     * Verifica si el nombre ya pertenece a otro servicio activo distinto al actual.
     * Se usa antes de modificar para prevenir duplicados sin bloquear el propio registro.
     *
     * @param servicio objeto Servicio con el idServicio actual y el nuevo nombre a verificar
     * @return true si otro registro activo tiene el mismo nombre
     */
    private boolean existeNombreExcluyendo(Servicio servicio) {
        String sql = "SELECT COUNT(*) FROM servicio "
                   + "WHERE LOWER(nombre) = ? AND estado = true AND id_servicio != ?";
        try {
            PreparedStatement ps = Conexion.getConexion().prepareStatement(sql);
            ps.setString(1, servicio.getNombre().toLowerCase());
            ps.setInt(2, servicio.getIdServicio());
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                return rs.getInt(1) > 0;
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }
}
