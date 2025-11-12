package Cliente;

import General.Avisos;
import General.ClienteCallbackInterface;
import General.GestorDatos;

import java.rmi.RemoteException;
import java.rmi.server.UnicastRemoteObject;

public class ClienteCallback extends UnicastRemoteObject implements ClienteCallbackInterface {
    private String idCliente;
    private GUICliente clienteGUI;
    public ClienteCallback(String idCliente) throws RemoteException{
        super();
        this.idCliente = idCliente;
    }

    public void setGui(GUICliente clienteGUI){
        this.clienteGUI = clienteGUI;
    }

    @Override
    public void notificarAlerta(Avisos alerta, GestorDatos datos) throws RemoteException {
        System.out.println("\n******************");
        System.out.println(" ¡AVISO!");
        System.out.println("**********************");

        String mensage = String.format(
                "¡AVISO!\n\n" +
                        "Tipo: %s\n" +
                        "Valor: %s (%s)\n" +
                        "Precio actual: %.2f€\n" +
                        "Umbral: %.2f€\n" +
                        "Variación: %+.2f%%",
                alerta.getTipo() == Avisos.TipoAviso.COMPRAR ? "COMPRA" : "VENTA",
                datos.getNombre(),
                datos.getSimbolo(),
                datos.getPrecio(),
                alerta.getUmbral(),
                datos.getPorcentajeCambio()
        );

        System.out.println("[CLIENT-CALLBACK] Mensaje: " + mensage);
        System.out.println("[CLIENT-CALLBACK] GUI es null: " + (clienteGUI == null));

        if (clienteGUI != null) {
            System.out.println("Llamando a GUI.()");
            clienteGUI.mostrarNotificacion(mensage,alerta,datos);
        } else {
            System.err.println("GUI es NULL, no se puede mostrar notificación");
            System.out.println(mensage);
        }

        System.out.println("aaaaaaaaaaaaAAAAAAAAAAAAAAAAAAAAAAAAAAaaaaaaaaaaa\n");
    }
    public void setGUI(GUICliente gui) {
        this.clienteGUI = gui;
    }
    @Override
    public String getIdCliente() throws RemoteException {
        return idCliente;
    }
}
