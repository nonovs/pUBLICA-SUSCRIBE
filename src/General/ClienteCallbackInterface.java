package General;

import java.rmi.Remote;
import java.rmi.RemoteException;

public interface ClienteCallbackInterface extends Remote {

    /*Notifica a un cliente de una alerta*/

    void notificarAlerta(Avisos alerta, GestorDatos datos) throws RemoteException;
    /*Devuelve el id del Cliente*/
    String getIdCliente() throws RemoteException;
}
