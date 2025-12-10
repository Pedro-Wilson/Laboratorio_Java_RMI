package br.ufc.qxd.entities;

/**
 * Classe abstrata que representa um pedido genérico
 * Base para os tipos específicos de pedidos (Comida, Bebida, Sobremesa)
 */
public abstract class Pedido implements Avaliavel {
    private static final long serialVersionUID = 1L;

    protected int idPedido;
    protected String nomeCliente;
    protected double preco;
    protected int nota;
    protected String comentario;
    protected String status; // Status do pedido (ex: Recebido, Em preparação, Pronto para entrega)
    private long tempoCriacao;

    /**
     * Construtor do pedido
     * @param id identificador único do pedido
     * @param cliente nome do cliente
     * @param preco preço do pedido
     */
    public Pedido(int id, String cliente, double preco) {
        this.idPedido = id;
        this.nomeCliente = cliente;
        this.preco = preco;
        this.nota = 0;
        this.comentario = "";
        this.tempoCriacao = System.currentTimeMillis();
    }

    /**
     * Avalia o pedido com uma nota e comentário
     * @param nota nota da avaliação
     * @param comentario comentário do cliente
     */
    @Override
    public void avaliar(int nota, String comentario) {
        this.nota = nota;
        this.comentario = comentario;
    }

    /**
     * Obtém a nota da avaliação
     * @return nota do pedido
     */
    @Override
    public int getNota() {
        return nota;
    }

    /**
     * Obtém o comentário da avaliação
     * @return comentário do pedido
     */
    @Override
    public String getComentario() {
        return comentario;
    }

    /**
     * Obtém o ID do pedido
     * @return id do pedido
     */
    public int getIdPedido() {
        return idPedido;
    }

    /**
     * Obtém o nome do cliente
     * @return nome do cliente
     */
    public String getNomeCliente() {
        return nomeCliente;
    }

    /**
     * Obtém o preço do pedido
     * @return preço em reais
     */
    public double getPreco() {
        return preco;
    }

    /**
     * Define o status do pedido
     * @param status novo status do pedido
     */
    public void setStatus(String status) {
        this.status = status;
    }

    /**
     * Obtém o status atual do pedido
     * @return status do pedido
     */
    public String getStatus() {
        return status;
    }

    public long getTempoCriacao() {
        return tempoCriacao;
    }

    @Override
    public String toString() {
        return "Pedido #" + idPedido + " (Cliente: " + nomeCliente + 
               ", Preço: R$" + String.format("%.2f", preco) + 
               ", Nota: " + nota + "★)";
    }
}
