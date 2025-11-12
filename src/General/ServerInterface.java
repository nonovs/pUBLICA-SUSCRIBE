package General;
import java.rmi.Remote;
import java.rmi.RemoteException;
import java.util.List;
import java.util.Map;

public interface ServerInterface extends Remote{

/*Registrar cliente con callback en el servidor*/

    void registrarCliente(String idCliente,ClienteCallbackInterface callback) throws RemoteException;


    /*Desregistra un cliente asociado al servidor*/
    void desregistrarCliente(String idCliente) throws RemoteException;

    /*Anhade una alerta a un  cliente*/
    String anhadirAlerta(Avisos alerta) throws RemoteException;
    /*Elimina una alerta especifica de un cliente*/
    boolean eliminarAlerta(String idAlerta,String idCliente) throws RemoteException;
    /*Obtiene todas las alertas de un cliente*/
    List<Avisos> obtenerAlertasCliente(String idCliente) throws RemoteException;
    /*Obtiene todos los datos de las acciones de una empresa*/
    Map<String,GestorDatos> getDatosAccionesEmpresa() throws RemoteException;

    /*Obtiene todos los datos de las acciones de una empresaespecifica*/
    GestorDatos obtenerDatosAccion(String simbolo) throws RemoteException;
    /*Verifica si el servidor esta activo*/
    boolean isServerActivo() throws RemoteException;
}
