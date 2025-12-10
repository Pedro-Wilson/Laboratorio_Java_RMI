package br.ufc.qxd.remote;

import java.rmi.Remote;
import java.rmi.RemoteException;

/**
 * Interface remota para o serviço de Despachante (Dispatcher)
 * Gerencia o despacho e rastreamento de pedidos
 * Todos os métodos lançam RemoteException conforme especificação RMI
 */
public interface DispatcherRemote extends Remote {
    
    /**
     * Despacha um pedido para entrega
     * @param idPedido ID do pedido a ser despachado
     * @param endereco endereço de entrega
     * @param nomeCliente nome do cliente
     * @return true se o pedido foi despachado com sucesso, false caso contrário
     * @throws RemoteException se houver erro na comunicação remota
     */
    boolean despacharPedido(int idPedido, String endereco, String nomeCliente) 
            throws RemoteException;
    
    /**
     * Rastreia o status de um pedido em entrega
     * @param idPedido ID do pedido
     * @return status atual do pedido (en rota, entregue, atraso, etc.)
     * @throws RemoteException se houver erro na comunicação remota
     */
    String rastrearPedido(int idPedido) 
            throws RemoteException;
    
    /**
     * Obtém informações de rastreamento detalhadas
     * @param idPedido ID do pedido
     * @return informações de localização, horário estimado, etc.
     * @throws RemoteException se houver erro na comunicação remota
     */
    String obterDetalhesRastreamento(int idPedido) 
            throws RemoteException;
    
    /**
     * Marca um pedido como entregue
     * @param idPedido ID do pedido
     * @param horaEntrega horário da entrega
     * @return true se a entrega foi registrada com sucesso
     * @throws RemoteException se houver erro na comunicação remota
     */
    boolean registrarEntrega(int idPedido, String horaEntrega) 
            throws RemoteException;
    
    /**
     * Obtém o número total de pedidos em despachante
     * @return quantidade de pedidos sendo processados
     * @throws RemoteException se houver erro na comunicação remota
     */
    int obterQuantidadePedidosPendentes() 
            throws RemoteException;
}
