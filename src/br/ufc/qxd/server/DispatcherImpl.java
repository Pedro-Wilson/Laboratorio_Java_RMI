package br.ufc.qxd.server;

import java.rmi.RemoteException;
import java.rmi.server.UnicastRemoteObject;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.atomic.AtomicInteger;

import br.ufc.qxd.entities.Pedido;
import br.ufc.qxd.remote.DispatcherRemote;

/**
 * Implementação do serviço remoto de Dispatcher (Despachante)
 * Estende UnicastRemoteObject e implementa DispatcherRemote
 */
public class DispatcherImpl extends UnicastRemoteObject implements DispatcherRemote {
    private static final long serialVersionUID = 1L;
    
    // Armazenamento de pedidos em entrega
    private Map<Integer, String> pedidosEmEntrega;
    private Map<Integer, String> pedidosEntregues;
    private Map<Integer, String> enderecos;
    
    /**
     * Construtor do DispatcherImpl
     * @throws RemoteException se houver erro na criação do objeto remoto
     */
    public DispatcherImpl() throws RemoteException {
        super();
        this.pedidosEmEntrega = new HashMap<>();
        this.pedidosEntregues = new HashMap<>();
        this.enderecos = new HashMap<>();
    }
    
    /**
     * Despacha um pedido para entrega
     */
    @Override
    public boolean despacharPedido(int idPedido, String endereco, String nomeCliente) 
            throws RemoteException {
        try {
            this.pedidosEmEntrega.put(idPedido, "Em rota - " + nomeCliente);
            this.enderecos.put(idPedido, endereco);
            
            System.out.println("[DISPATCHER] Pedido #" + idPedido + " despachado para " + endereco);
            return true;
        } catch (Exception e) {
            System.err.println("[DISPATCHER] Erro ao despachar pedido: " + e.getMessage());
            return false;
        }
    }
    
    /**
     * Rastreia o status de um pedido
     */
    @Override
    public String rastrearPedido(int idPedido) throws RemoteException {
        if (this.pedidosEntregues.containsKey(idPedido)) {
            System.out.println("[DISPATCHER] Rastreamento de pedido #" + idPedido + " (entregue)");
            return "Pedido #" + idPedido + " - Entregue";
        } else if (this.pedidosEmEntrega.containsKey(idPedido)) {
            System.out.println("[DISPATCHER] Rastreamento de pedido #" + idPedido + " (em rota)");
            return "Pedido #" + idPedido + " - " + this.pedidosEmEntrega.get(idPedido);
        }
        return "Pedido #" + idPedido + " - Não encontrado";
    }
    
    /**
     * Obtém detalhes de rastreamento
     */
    @Override
    public String obterDetalhesRastreamento(int idPedido) throws RemoteException {
        String endereco = this.enderecos.get(idPedido);
        String status = rastrearPedido(idPedido);
        
        if (endereco != null) {
            return status + "\nEndereço: " + endereco + "\nTempo estimado: 30 minutos";
        }
        return status;
    }
    
    /**
     * Registra a entrega de um pedido
     */
    @Override
    public boolean registrarEntrega(int idPedido, String horaEntrega) 
            throws RemoteException {
        try {
            if (this.pedidosEmEntrega.containsKey(idPedido)) {
                this.pedidosEmEntrega.remove(idPedido);
                this.pedidosEntregues.put(idPedido, horaEntrega);
                
                System.out.println("[DISPATCHER] Pedido #" + idPedido + " entregue às " + horaEntrega);
                return true;
            }
            return false;
        } catch (Exception e) {
            System.err.println("[DISPATCHER] Erro ao registrar entrega: " + e.getMessage());
            return false;
        }
    }
    
    /**
     * Retorna quantidade de pedidos pendentes
     */
    @Override
    public int obterQuantidadePedidosPendentes() throws RemoteException {
        int quantidade = this.pedidosEmEntrega.size();
        System.out.println("[DISPATCHER] Total de pedidos pendentes: " + quantidade);
        return quantidade;
    }
    
    /**
     * Retorna informações do servidor
     */
    public String obterInfo() {
        return "DispatcherImpl - Pedidos em entrega: " + this.pedidosEmEntrega.size() + 
               ", Entregues: " + this.pedidosEntregues.size();
    }
}
