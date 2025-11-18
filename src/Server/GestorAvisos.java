package Server;

import General.Avisos;
import General.ClienteCallbackInterface;
import General.GestorDatos;

import java.rmi.RemoteException;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;

/**
 * Gestiona las alertas de los clientes y las verifica contra los datos del mercado
 */
public class GestorAvisos {

    private final Server servidor;

    // Mapa de alertas: idAlerta --> Aviso
    private final Map<String, Avisos> alertas;

    /**
     * Constructor
     */
    public GestorAvisos(Server servidor) {
        this.servidor = servidor;
        this.alertas = new ConcurrentHashMap<>();
        System.out.println(" Inicializado");
    }

    /**
     * Añade una nueva alerta
     */
    public String añadirAlerta(Avisos alerta) {
        alertas.put(alerta.getId(), alerta);
        System.out.println(" Alerta añadida: " + alerta);
        return alerta.getId();
    }

    /**
     * Elimina una alerta específica
     */
    public boolean eliminarAlerta(String idAlerta, String idCliente) {
        Avisos alerta = alertas.get(idAlerta);

        // Verificar que la alerta existe y pertenece al cliente
        if (alerta != null && alerta.getIdCliente().equals(idCliente)) {
            alertas.remove(idAlerta);
            System.out.println("Alerta eliminada: " + idAlerta);
            return true;
        }

        System.out.println(" No se pudo eliminar alerta: " + idAlerta);
        return false;
    }

    /**
     * Elimina todas las alertas de un cliente
     */
    public void eliminarAlertasCliente(String idCliente) {
        List<String> alertasAEliminar = alertas.values().stream()
                .filter(a -> a.getIdCliente().equals(idCliente))
                .map(Avisos::getId)
                .collect(Collectors.toList());

        alertasAEliminar.forEach(alertas::remove);

        System.out.println(" Eliminadas " + alertasAEliminar.size() +
                " alertas del cliente " + idCliente);
    }

    /**
     * Obtiene todas las alertas de un cliente
     */
    public List<Avisos> obtenerAlertasCliente(String idCliente) {
        return alertas.values().stream()
                .filter(a -> a.getIdCliente().equals(idCliente))
                .collect(Collectors.toList());
    }

    /**
     * Verifica todas las alertas contra los datos actuales del mercado
     */
    public void verificarAlertas(Map<String, GestorDatos> datosActuales) {
        System.out.println(" Verificando " + alertas.size() + " alertas...");

        List<String> alertasActivadas = new ArrayList<>();

        for (Avisos alerta : alertas.values()) {
            GestorDatos datos = datosActuales.get(alerta.getSimbolo());

            if (datos != null && alerta.AvisoActivo(datos.getPrecio())) {
                System.out.println(" ¡ALERTA ACTIVADA! " + alerta);

                // Notificar al cliente
                notificarCliente(alerta, datos);

                // Marcar para eliminación (una alerta solo se dispara una vez)
                alertasActivadas.add(alerta.getId());
            }
        }

        // Eliminar alertas que ya se dispararon
        alertasActivadas.forEach(id -> {
            alertas.remove(id);
            System.out.println("Alerta eliminada tras activación: " + id);
        });
    }

    /**
     * Notifica a un cliente sobre una alerta activada
     */
    private void notificarCliente(Avisos alerta, GestorDatos datos) {
        try {
            ClienteCallbackInterface callback = servidor.obtenerCallbackCliente(alerta.getIdCliente());

            if (callback != null) {
                callback.notificarAlerta(alerta, datos);
                System.out.println(" Cliente " + alerta.getIdCliente() + " notificado");
            } else {
                System.err.println("ERROR Callback no encontrado para " +
                        alerta.getIdCliente());
            }

        } catch (RemoteException e) {
            System.err.println("ERROR al notificar cliente: " + e.getMessage());
            e.printStackTrace();
        }
    }


}