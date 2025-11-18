package Cliente;
import General.*;
import java.rmi.NotBoundException;
import java.rmi.RemoteException;
import java.rmi.registry.LocateRegistry;
import java.rmi.registry.Registry;
import java.util.List;
import java.util.Map;
import java.util.UUID;

public class Cliente {

    private static final String SERVER_HOST="localhost";//Establezco donde se hostea el server
    private static final int SERVER_PORT=1099;//Establezco el puerto del server
    private static final String SERVICE_NAME= "ServicioAlertasBolsa";//Establezco el nombre del servicio que voy a crear

    private String idCliente;
    private ServerInterface server;
    private ClienteCallback callback;

    public  Cliente() throws RemoteException{
        this.idCliente= "Cliente-"+ UUID.randomUUID().toString().substring(0, 8);//Genero un id de cliente aleatorio
        this.callback= new ClienteCallback(idCliente);

    }
    /*Funcion para conectar al servidor*/
    public boolean conectar(){
        try {
            Registry registry = LocateRegistry.getRegistry(SERVER_HOST, SERVER_PORT);
            server = (ServerInterface) registry.lookup(SERVICE_NAME);
            server.registrarCliente(idCliente,callback);
            return true;
        } catch (RemoteException | NotBoundException e) {
            System.err.println("[INTERFAZ-CLIENTE] ERROR: " + e.getMessage());
            e.printStackTrace();
            return false;
        }
    }
    /*Funcion para desconectar del servidor*/
    public void desconectar(){
        try {
            if (server != null) {
                server.desregistrarCliente(idCliente);
                server = null;}
        } catch (RemoteException e) {
            System.err.println("[CLIENTE] ERROR: " + e.getMessage());
        }
    }

    /*Me permikte anadir un aviso */
    public String anhadirAviso(String simbolo,Avisos.TipoAviso Tipoaviso, double umbral){
        try {
            Avisos aviso = new Avisos(simbolo,Tipoaviso,umbral,idCliente);
            String idAlerta=server.anhadirAlerta(aviso);
            System.out.println("Alerta anhadida con ID: " + idAlerta);
            return idAlerta;
        }catch (RemoteException e){
            System.err.println(" ERROR en cliente: " + e.getMessage());
            return null;
        }

    }

    /*saco una alerta*/
    public boolean quitarAlerta(String idAlerta){
        try {
            boolean quitada = server.eliminarAlerta(idAlerta,idCliente);
            if (quitada){
                System.out.println("Alerta eliminada con ID: " + idAlerta);
            }else{
                System.out.println("No se pudo eliminar la alerta con ID: " + idAlerta);
            }
            return quitada;
        }catch (RemoteException e){
            System.err.println(" ERROR en cliente  a la hora de quitar alerta: " + e.getMessage());
            return false;
        }
    }

    /*Obtiene todos los avisos que tiene activas un cliente**/
    public List<Avisos> getAvisosCliente(){
        try {
            return server.obtenerAlertasCliente(idCliente);
        }catch (RemoteException e){
            System.err.println(" ERROR en cliente  a la hora de obtener alertas: " + e.getMessage());
            return null;
        }
    }

    /*Obtiene todos los datos actuales de las acciones*/
    public Map<String,GestorDatos> getDatosAccionesEmpresa(){
        System.out.println("[CLIENTE] Solicitando datos al servidor...");
        try {
            Map<String , GestorDatos> datos=server.getDatosAccionesEmpresa();
            System.out.println("[CLIENTE] Datos: " +(datos != null ? datos.size() + " valores" : "NULL"));
            if (datos != null) {
                System.out.println("[CLIENTE] Primer valor: " + datos.values().iterator().next());
            }
            return datos;
        }catch (RemoteException e){
            System.err.println(" ERROR en cliente  a la hora de obtener datos de acciones: " + e.getMessage());
            return null;
        }
    }
    /*Obtiene los datos de una accion especifica*/
    public GestorDatos obtenerDatosAccion(String simbolo){
        System.out.println("[CLIENTE] Solicitando datos al servidor...");
        try {
            GestorDatos datos=server.obtenerDatosAccion(simbolo);
            System.out.println("[CLIENTE] Datos: " +(datos != null ? datos.toString() : "NULL"));
            return datos;
        }catch (RemoteException e){
            System.err.println(" ERROR en cliente  a la hora de obtener datos de acciones: " + e.getMessage());
            return null;
        }
    }
    /*Compruebo que el servidor esta activo*/
    public boolean estaServidorActivo(){
        try {
            if (server == null) {
                return false;
            }
            return server.isServerActivo();
        }catch (RemoteException e){
            System.err.println(" ERROR en cliente  a la hora de comprobar si el servidor esta activo: " + e.getMessage());
            return false;
        }
    }

    public String getIdCliente(){
        return idCliente;
    }
    public ClienteCallback getCallback(){
        return callback;
    }
    /*Tenog el main asi tambien debugeo en la terminal */
    public static void main(String[] args) {
        try {
            Cliente cliente = new Cliente();

            if (!cliente.conectar()) {
                System.err.println("No se pudo conectar al servidor");
                return;
            }

            // Ejemplo de uso por consola
            System.out.println("\n=== Datos actuales ===");
            Map<String, GestorDatos> data = cliente.getDatosAccionesEmpresa();
            if (data != null) {
                data.values().stream()
                        .limit(5)
                        .forEach(System.out::println);
            }

            // Añadir alerta de ejemplo
            System.out.println("\n=== Añadiendo alerta de prueba ===");
            cliente.anhadirAviso("SAN", Avisos.TipoAviso.COMPRAR, 3.50);

            // Esperar notificaciones
            System.out.println("\nEsperando notificaciones... (Ctrl+C para salir)");

            // Añadir shutdown hook
            Runtime.getRuntime().addShutdownHook(new Thread(() -> {
                cliente.desconectar();
            }));

            // Mantener el programa ejecutándose
            Thread.currentThread().join();

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
