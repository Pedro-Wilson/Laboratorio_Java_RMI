package br.ufc.qxd.remote;

import java.rmi.Remote;
import java.rmi.RemoteException;
import br.ufc.qxd.entities.Bebida;
import br.ufc.qxd.entities.PedidoBebida;
import br.ufc.qxd.entities.PedidoComida;
import br.ufc.qxd.entities.PedidoSobremesa;
import br.ufc.qxd.entities.Sobremesa;

/**
 * Interface remota para o serviço de Restaurante
 * Define os métodos disponíveis para clientes remotos
 * Todos os métodos lançam RemoteException conforme especificação RMI
 */
public interface RestauranteRemote extends Remote {
    
    /**
     * Realiza um pedido de comida
     * @param nomeCliente nome do cliente
     * @param nomePrato nome do prato desejado
     * @param preco preço do prato
     * @param observacoes observações especiais (ex: sem cebola)
     * @return PedidoComida com ID e status
     * @throws RemoteException se houver erro na comunicação remota
     */
    PedidoComida pedirComida(String nomeCliente, String nomePrato, double preco, String observacoes) 
            throws RemoteException;
    
    /**
     * Realiza um pedido de bebida
     * @param nomeCliente nome do cliente
     * @param nomeBebida nome da bebida desejada
     * @param preco preço da bebida
     * @param volumeMl volume em mililitros
     * @return PedidoBebida com ID e status
     * @throws RemoteException se houver erro na comunicação remota
     */
    PedidoBebida pedirBebida(String nomeCliente, String nomeBebida, double preco, int volumeMl) 
            throws RemoteException;
    
    /**
     * Realiza um pedido de sobremesa
     * @param nomeCliente nome do cliente
     * @param nomeSobremesa nome da sobremesa desejada
     * @param preco preço da sobremesa
     * @param contemLactose se a sobremesa contém lactose
     * @return PedidoSobremesa com ID e status
     * @throws RemoteException se houver erro na comunicação remota
     */
    PedidoSobremesa pedirSobremesa(String nomeCliente, String nomeSobremesa, double preco, boolean contemLactose) 
            throws RemoteException;
    
    /**
     * Realiza um pedido de comida por ID
     * @param nomeCliente nome do cliente
     * @param idPrato ID do prato desejado
     * @return PedidoComida com ID e status
     * @throws RemoteException se houver erro na comunicação remota
     */
    PedidoComida pedirComidaPorId(String nomeCliente, int idPrato) throws RemoteException;

    /**
     * Realiza um pedido de bebida por ID
     * @param nomeCliente nome do cliente
     * @param idBebida ID da bebida desejada
     * @return PedidoBebida com ID e status
     * @throws RemoteException se houver erro na comunicação remota
     */
    PedidoBebida pedirBebidaPorId(String nomeCliente, int idBebida) throws RemoteException;

    /**
     * Realiza um pedido de sobremesa por ID
     * @param nomeCliente nome do cliente
     * @param idSobremesa ID da sobremesa desejada
     * @return PedidoSobremesa com ID e status
     * @throws RemoteException se houver erro na comunicação remota
     */
    PedidoSobremesa pedirSobremesaPorId(String nomeCliente, int idSobremesa) throws RemoteException;
    
    /**
     * Realiza um pedido de comida por ID com observação
     * @param nomeCliente nome do cliente
     * @param idPrato ID do prato desejado
     * @param observacao observação especial para o pedido
     * @return PedidoComida com ID e status
     * @throws RemoteException se houver erro na comunicação remota
     */
    PedidoComida pedirComidaPorId(String nomeCliente, int idPrato, String observacao) throws RemoteException;
    
    /**
     * Consulta o cardápio de bebidas disponíveis
     * @return array de Bebidas disponíveis
     * @throws RemoteException se houver erro na comunicação remota
     */
    Bebida[] obterCardapioBebidas() 
            throws RemoteException;
    
    /**
     * Consulta o cardápio de comidas disponíveis
     * @return array de Strings descrevendo as comidas disponíveis
     * @throws RemoteException se houver erro na comunicação remota
     */
    String[] obterCardapioComidas() 
            throws RemoteException;
    
    /**
     * Consulta o cardápio de sobremesas disponíveis
     * @return array de Sobremesas disponíveis
     * @throws RemoteException se houver erro na comunicação remota
     */
    Sobremesa[] obterCardapioSobremesas() 
            throws RemoteException;
    
    /**
     * Consulta o status de um pedido
     * @param idPedido ID do pedido
     * @return status do pedido (em preparação, pronto, entregue, etc.)
     * @throws RemoteException se houver erro na comunicação remota
     */
    String consultarPedido(int idPedido) 
            throws RemoteException;
    
    /**
     * Obtém informações completas de um pedido
     * @param idPedido ID do pedido
     * @return objeto com detalhes do pedido
     * @throws RemoteException se houver erro na comunicação remota
     */
    Object obterDetalhePedido(int idPedido) 
            throws RemoteException;

    /**
     * Lista todos os pedidos
     * @return String contendo a lista de pedidos
     * @throws RemoteException se houver erro na comunicação remota
     */
    String listarPedidos() throws RemoteException;

    /**
     * Atualiza o status de um pedido
     * @param idPedido ID do pedido
     * @param novoStatus novo status do pedido
     * @return true se o status foi atualizado com sucesso, false caso contrário
     * @throws RemoteException se houver erro na comunicação remota
     */
    boolean atualizarStatusPedido(int idPedido, String novoStatus) throws RemoteException;

    /**
     * Avalia um pedido com uma nota e um comentário.
     * @param idPedido ID do pedido a ser avaliado
     * @param nota Nota dada pelo cliente (1 a 5)
     * @param comentario Comentário do cliente
     * @return true se a avaliação foi registrada com sucesso, false caso contrário
     * @throws RemoteException se houver erro na comunicação remota
     */
    boolean avaliarPedido(int idPedido, int nota, String comentario) throws RemoteException;
}
