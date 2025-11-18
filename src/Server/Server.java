package Server;

import General.*;
import java.rmi.RemoteException;
import java.rmi.registry.LocateRegistry;
import java.rmi.registry.Registry;
import java.rmi.server.UnicastRemoteObject;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Servidor RMI
 */
public class Server extends UnicastRemoteObject implements ServerInterface {

    private static final int PUERTO = 1099;
    private static final String NOMBRE_SERVICIO = "ServicioAlertasBolsa";

    // Mapa de clientes registrados: idCliente -> callback
    private final Map<String, ClienteCallbackInterface> clientesRegistrados;

    // Gestor de alertas
     final GestorAvisos gestorAvisos;

    // Actualizador de datos de mercado
    private final ActualizadorDatos actualizadorDatos;


    public Server() throws RemoteException {
        super();
        this.clientesRegistrados = new ConcurrentHashMap<>();
        this.gestorAvisos = new GestorAvisos(this);
        this.actualizadorDatos = new ActualizadorDatos(this);

        System.out.println("Servidor inicializado");
    }

    @Override
    public void registrarCliente(String idCliente, ClienteCallbackInterface callback) throws RemoteException {
        clientesRegistrados.put(idCliente, callback);//Registro un nuevo cliente
        System.out.println("Cliente registrado: " + idCliente);
        System.out.println("Total clientes conectados: " + clientesRegistrados.size());
    }

    @Override
    public void desregistrarCliente(String idCliente) throws RemoteException {
        clientesRegistrados.remove(idCliente);//Elimino un cliente
        gestorAvisos.eliminarAlertasCliente(idCliente);
        System.out.println("Cliente desregistrado: " + idCliente);
        System.out.println("Total clientes conectados: " + clientesRegistrados.size());
    }

    @Override
    public String anhadirAlerta(Avisos alerta) throws RemoteException {
        String idAlerta = gestorAvisos.añadirAlerta(alerta);//Almaceno una nueva alerta en el gestorDe avisos
        System.out.println("Alerta añadida: " + idAlerta + " para " + alerta.getIdCliente());
        return idAlerta;
    }

    @Override
    public boolean eliminarAlerta(String idAlerta, String idCliente) throws RemoteException {
        boolean eliminada = gestorAvisos.eliminarAlerta(idAlerta, idCliente);
        if (eliminada) {
            System.out.println("Alerta eliminada: " + idAlerta);
        } else {
            System.out.println("No se pudo eliminar alerta: " + idAlerta);
        }
        return eliminada;
    }

    @Override
    public List<Avisos> obtenerAlertasCliente(String idCliente) throws RemoteException {
        List<Avisos> alertas = gestorAvisos.obtenerAlertasCliente(idCliente);
        System.out.println("Solicitadas alertas de " + idCliente + ": " + alertas.size());
        return alertas;
    }

    @Override
    public Map<String, GestorDatos> getDatosAccionesEmpresa() throws RemoteException {
        Map<String, GestorDatos> datos = actualizadorDatos.obtenerDatosActuales();
        System.out.println("Solicitados datos de mercado: " + datos.size() + " valores");
        return datos;
    }

    @Override
    public GestorDatos obtenerDatosAccion(String simbolo) throws RemoteException {
        GestorDatos datos = actualizadorDatos.obtenerDatosAccion(simbolo);
        System.out.println("Solicitados datos de " + simbolo);
        return datos;
    }

    @Override
    public boolean isServerActivo() throws RemoteException {
        return true;
    }

    /**
     * Obtiene el callback de un cliente
     */
    public ClienteCallbackInterface obtenerCallbackCliente(String idCliente) {
        return clientesRegistrados.get(idCliente);
    }

    /**
     * Inicia el servidor RMI
     */
    public void iniciar() {
        try {
            // Crear el registro RMI
            Registry registry = LocateRegistry.createRegistry(PUERTO);

            // Vincular el servidor al registro
            registry.rebind(NOMBRE_SERVICIO, this);

            System.out.println("");
            System.out.println("SERVIDOR DE ALERTAS PARA MILLONARIOS ACTIVO    ");
            System.out.println("");
            System.out.println("Puerto: " + PUERTO);
            System.out.println("Servicio: " + NOMBRE_SERVICIO);
            System.out.println(" Esperando clientes...\n");

            // Iniciar actualizador de datos
            actualizadorDatos.iniciar();

        } catch (Exception e) {
            System.err.println("ERROR al iniciar servidor: " + e.getMessage());
            e.printStackTrace();
        }
    }

    /**
     * Método main para ejecutar el servidor
     */
    public static void main(String[] args) {
        try {
            Server servidor = new Server();
            servidor.iniciar();

            // Mantener el servidor ejecutándose
            System.out.println("Ctrl+C para detener el servidor\n");

            // Shutdown hook para limpieza
            Runtime.getRuntime().addShutdownHook(new Thread(() -> {
                System.out.println("\n Deteniendo servidor...");
                servidor.actualizadorDatos.detener();
                System.out.println(" Servidor detenido");
            }));

            // Mantener vivo
            Thread.currentThread().join();

        } catch (Exception e) {
            System.err.println("Error : " + e.getMessage());
            e.printStackTrace();
            System.exit(1);
        }
    }
}