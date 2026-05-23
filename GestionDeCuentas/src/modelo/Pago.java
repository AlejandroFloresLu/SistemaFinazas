package modelo;

import datos.CuentaMD;
import datos.PagoMD;
import datos.ServicioMD;
import java.sql.ResultSet;
import java.util.List;

/**
 * Clase de entidad que representa una transacción financiera del usuario,
 * ya sea un gasto o un ingreso asociado a una cuenta y un servicio.
 * Contiene los atributos, las validaciones propias y delega la persistencia
 * en la clase PagoMD de la capa de datos.
 * Capa: Modelo.
 *
 * @author Alejandro Flores
 */
public class Pago {

    // Valores válidos para el campo tipo
    public static final String TIPO_GASTO   = "Gasto";
    public static final String TIPO_INGRESO = "Ingreso";

    // Atributos de la entidad, inicializados con valores seguros por defecto
    private int     idPago      = 0;
    private int     idCuenta    = 0;
    private int     idServicio  = 0;
    private String  cuentaNombre = "";
    private String  servicioNombre = "";
    private String  tipo        = "";
    private double  monto       = 0.0;
    private String  descripcion = "";
    private boolean estado      = true;

    /**
     * Constructor vacío requerido para instanciar la entidad sin datos previos.
     */
    public Pago() {}

    // -------------------------------------------------------------------------
    // Getters y setters
    // -------------------------------------------------------------------------

    public int getIdPago() {
        return idPago;
    }

    public void setIdPago(int idPago) {
        this.idPago = idPago;
    }

    /**
     * Asocia este pago con una cuenta extrayendo su identificador del objeto.
     * De esta forma se evita pasar valores primitivos sueltos entre capas.
     *
     * @param cuenta objeto Cuenta del que se obtiene el idCuenta
     */
    public void setCuenta(Cuenta cuenta) {
        if (cuenta != null) {
            this.idCuenta = cuenta.getIdCuenta();
        }
    }

    // Permite asignar el idCuenta directamente cuando se construye desde un ResultSet
    public void setCuentaIdForInternalUse(int id) {
        this.idCuenta = id;
    }

    public int getCuentaId() {
        return idCuenta;
    }

    /**
     * Asocia este pago con un servicio extrayendo su identificador del objeto.
     * De esta forma se evita pasar valores primitivos sueltos entre capas.
     *
     * @param servicio objeto Servicio del que se obtiene el idServicio
     */
    public void setServicio(Servicio servicio) {
        if (servicio != null) {
            this.idServicio = servicio.getIdServicio();
        }
    }

    // Permite asignar el idServicio directamente cuando se construye desde un ResultSet
    public void setServicioIdForInternalUse(int id) {
        this.idServicio = id;
    }

    public String getCuentaNombre() {
        return cuentaNombre;
    }

    public void setCuentaNombre(String cuentaNombre) {
        this.cuentaNombre = cuentaNombre != null ? cuentaNombre : "";
    }

    public String getServicioNombre() {
        return servicioNombre;
    }

    public void setServicioNombre(String servicioNombre) {
        this.servicioNombre = servicioNombre != null ? servicioNombre : "";
    }

    public int getServicioId() {
        return idServicio;
    }

    public String getTipo() {
        return tipo;
    }

    public void setTipo(String tipo) {
        this.tipo = tipo;
    }

    public double getMonto() {
        return monto;
    }

    public void setMonto(double monto) {
        this.monto = monto;
    }

    public String getDescripcion() {
        return descripcion;
    }

    public void setDescripcion(String descripcion) {
        this.descripcion = descripcion != null ? descripcion : "";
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
     * Verifica que el monto del pago sea un valor positivo mayor que cero.
     * Debe llamarse siempre antes de intentar insertar o modificar un pago.
     *
     * @return true si el monto es mayor que 0, false en caso contrario
     */
    public boolean validarMonto() {
        return monto > 0;
    }

    /**
     * Persiste el pago actual en la base de datos delegando la operación
     * en la clase PagoMD de la capa de datos.
     * @return true si la inserción fue exitosa, false en caso contrario
     */
    public boolean grabarPago() {
        PagoMD pagoMD = new PagoMD();
        return pagoMD.insertar(this);
    }

    /**
     * Consulta todos los pagos activos sin aplicar ningún filtro.
     *
     * @return ResultSet con el listado completo de pagos activos
     */
    public ResultSet buscarPagos() {
        PagoMD pagoMD = new PagoMD();
        return pagoMD.consultar();
    }

    /**
     * Consulta pagos activos aplicando los criterios de búsqueda que
     * contenga el objeto filtro (cuenta, servicio, tipo).
     *
     * @param filtro objeto Pago con los campos a utilizar como criterio de búsqueda
     * @return ResultSet con los pagos que coincidan con el filtro
     */
    public ResultSet buscarPagos(Pago filtro) {
        PagoMD pagoMD = new PagoMD();
        return pagoMD.consultar(filtro);
    }

    /**
     * Carga la lista de cuentas activas desde la capa de datos.
     * @return lista de `Cuenta`
     */
    public static List<Cuenta> cargarCuentas() {
        CuentaMD cuentaMD = new CuentaMD();
        return cuentaMD.cargarCuentasList();
    }

    /**
     * Carga la lista de servicios activos desde la capa de datos.
     * @return lista de `Servicio`
     */
    public static List<Servicio> cargarServicios() {
        ServicioMD servicioMD = new ServicioMD();
        return servicioMD.cargarServiciosList();
    }

    /**
     * Modifica el pago actual en la base de datos.
     * @return true si la modificación fue exitosa
     */
    public boolean modificarPago() {
        PagoMD pagoMD = new PagoMD();
        return pagoMD.modificar(this);
    }

    /**
     * Elimina físicamente el pago actual.
     * @return true si la eliminación fue exitosa
     */
    public boolean eliminarPago() {
        PagoMD pagoMD = new PagoMD();
        return pagoMD.eliminar(this);
    }

    /**
     * Devuelve una lista de todos los pagos activos.
     * @return List de pagos
     */
    public static List<Pago> cargarPagosListTodos() {
        PagoMD pagoMD = new PagoMD();
        return pagoMD.cargarPagosList();
    }

    /**
     * Devuelve una lista de todos los pagos sin filtros aplicados.
     * @return List de pagos
     */
    public static List<Pago> consultarListTodos() {
        PagoMD pagoMD = new PagoMD();
        return pagoMD.consultarList();
    }

    /**
     * Devuelve una lista de pagos aplicando los filtros de este objeto.
     * @return List de pagos
     */
    public List<Pago> consultarListFiltro() {
        PagoMD pagoMD = new PagoMD();
        return pagoMD.consultarList(this);
    }
}
