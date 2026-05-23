package modelo;

import datos.ServicioMD;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/**
 * Clase de entidad que representa un servicio o categoría de pago
 * dentro del sistema de gestión financiera personal.
 * Contiene los atributos, validaciones propias y delega la persistencia
 * en la clase ServicioMD de la capa de datos.
 * Capa: Modelo.
 *
 * @author Alejandro Flores
 */
public class Servicio {

    // Atributos de la entidad, inicializados con valores seguros por defecto
    private int     idServicio = 0;
    private String  nombre     = "";
    private boolean estado     = true;

    /**
     * Constructor vacío requerido para instanciar la entidad sin datos previos.
     */
    public Servicio() {}

    // -------------------------------------------------------------------------
    // Getters y setters
    // -------------------------------------------------------------------------

    public int getIdServicio() {
        return idServicio;
    }

    public void setIdServicio(int idServicio) {
        this.idServicio = idServicio;
    }

    public String getNombre() {
        return nombre;
    }

    /**
     * Asigna el nombre del servicio aplicando trim() y toLowerCase()
     * para normalizar el texto antes de guardarlo.
     *
     * @param nombre texto ingresado por el usuario
     */
    public void setNombre(String nombre) {
        if (nombre != null) {
            this.nombre = nombre.trim().toLowerCase();
        } else {
            this.nombre = "";
        }
    }

    public boolean getEstado() {
        return estado;
    }

    public void setEstado(boolean estado) {
        this.estado = estado;
    }

    // -------------------------------------------------------------------------
    // Lógica de negocio
    // -------------------------------------------------------------------------

    /**
     * Verifica que el nombre del servicio no esté vacío antes de guardarlo.
     * Es el único campo obligatorio para esta entidad.
     *
     * @return true si el nombre es válido, false si está vacío o es nulo
     */
    public boolean verificarDP() {
        return nombre != null && !nombre.trim().isEmpty();
    }

    /**
     * Restablece todos los atributos a sus valores por defecto.
     * Se utiliza para limpiar el formulario después de una operación.
     */
    public void limpiarDatos() {
        idServicio = 0;
        nombre     = "";
        estado     = true;
    }

    /**
     * Persiste el servicio actual en la base de datos delegando la operación
     * en la clase ServicioMD de la capa de datos.
     * @return true si la inserción fue exitosa
     */
    public boolean grabarDP() {
        ServicioMD servicioMD = new ServicioMD();
        return servicioMD.insertar(this);
    }

    /**
     * Modifica el servicio actual en la base de datos.
     * @return true si la modificación fue exitosa
     */
    public boolean modificarDP() {
        ServicioMD servicioMD = new ServicioMD();
        return servicioMD.modificar(this);
    }

    /**
     * Borra lógicamente el servicio actual.
     * @return true si la operación fue exitosa
     */
    public boolean borrarDP() {
        ServicioMD servicioMD = new ServicioMD();
        return servicioMD.borrar(this);
    }

    /**
     * Consulta todos los servicios para la vista.
     * @return ResultSet con los servicios
     */
    public static ResultSet consultarTodos() {
        ServicioMD servicioMD = new ServicioMD();
        return servicioMD.consultar();
    }

    /**
     * Consulta servicios filtrados.
     * @return ResultSet con los servicios filtrados
     */
    public ResultSet consultarFiltro() {
        ServicioMD servicioMD = new ServicioMD();
        return servicioMD.consultar(this);
    }

    /**
     * Carga todos los servicios.
     * @return ResultSet con los servicios cargados
     */
    public static ResultSet cargarServiciosTodos() {
        ServicioMD servicioMD = new ServicioMD();
        return servicioMD.cargarServicios();
    }

    /**
     * Consulta todos los servicios activos sin aplicar ningún filtro.
     *
     * @return ResultSet con el listado completo de servicios activos
     */
    public List<Servicio> buscarServicios() {
        List<Servicio> lista = new ArrayList<>();
        ServicioMD servicioMD = new ServicioMD();
        ResultSet rs = servicioMD.consultar();
        try {
            if (rs != null) {
                while (rs.next()) {
                    Servicio s = new Servicio();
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

    /**
     * Consulta servicios activos filtrando por nombre según el objeto filtro.
     *
     * @param filtro objeto Servicio con el nombre a usar como criterio de búsqueda
     * @return ResultSet con los servicios que coincidan con el filtro
     */
    public List<Servicio> buscarServicios(Servicio filtro) {
        List<Servicio> lista = new ArrayList<>();
        ServicioMD servicioMD = new ServicioMD();
        ResultSet rs = servicioMD.consultar(filtro);
        try {
            if (rs != null) {
                while (rs.next()) {
                    Servicio s = new Servicio();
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

    /**
     * Verifica si el servicio tiene pagos activos asociados en la base de datos.
     * Se utiliza para bloquear la eliminación de servicios con movimientos registrados.
     *
     * @return true si el servicio tiene pagos asociados, false en caso contrario
     */
    public boolean verificarMovimientos() {
        ServicioMD servicioMD = new ServicioMD();
        return servicioMD.verificarMovimientos(this);
    }
}
