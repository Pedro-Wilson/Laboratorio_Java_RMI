package br.ufc.qxd.remote;

import java.rmi.Remote;
import java.rmi.RemoteException;
import br.ufc.qxd.entities.Pedido;

/**
 * Interface remota para o serviço de Avaliação
 * Permite que clientes avaliem pedidos realizados
 * Todos os métodos lançam RemoteException conforme especificação RMI
 */
public interface AvaliadorRemote extends Remote {
    
    /**
     * Avalia um pedido realizado
     * @param idPedido ID do pedido a ser avaliado
     * @param nota nota da avaliação (0-5 estrelas)
     * @param comentario comentário do cliente sobre o pedido
     * @return true se a avaliação foi registrada com sucesso
     * @throws RemoteException se houver erro na comunicação remota
     */
    boolean avaliarPedido(int idPedido, int nota, String comentario) 
            throws RemoteException;
    
    /**
     * Obtém a avaliação de um pedido
     * @param idPedido ID do pedido
     * @return objeto Pedido com as informações de avaliação
     * @throws RemoteException se houver erro na comunicação remota
     */
    Pedido obterAvaliacao(int idPedido) 
            throws RemoteException;
    
    /**
     * Obtém a nota média de avaliações
     * @return média aritmética das notas de todos os pedidos avaliados
     * @throws RemoteException se houver erro na comunicação remota
     */
    double obterMediaAvaliacoes() 
            throws RemoteException;
    
    /**
     * Obtém a quantidade de pedidos avaliados
     * @return número total de pedidos com avaliação
     * @throws RemoteException se houver erro na comunicação remota
     */
    int obterQuantidadeAvaliacoes() 
            throws RemoteException;
    
    /**
     * Retorna o melhor comentário entre as avaliações
     * @return comentário com maior nota registrado
     * @throws RemoteException se houver erro na comunicação remota
     */
    String obterMelhorComentario() 
            throws RemoteException;
    
    /**
     * Verifica se um pedido já foi avaliado
     * @param idPedido ID do pedido
     * @return true se o pedido foi avaliado, false caso contrário
     * @throws RemoteException se houver erro na comunicação remota
     */
    boolean pedidoJaAvaliado(int idPedido) 
            throws RemoteException;
}
