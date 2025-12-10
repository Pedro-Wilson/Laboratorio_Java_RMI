package br.ufc.qxd.entities;

/**
 * Representa um pedido de comida
 * Estende Pedido com informações específicas de pratos e observações
 */
public class PedidoComida extends Pedido {
    private static final long serialVersionUID = 1L;

    private String nomePrato;
    private String observacoes;

    /**
     * Construtor do pedido de comida
     * @param id identificador único do pedido
     * @param cliente nome do cliente
     * @param preco preço do prato
     * @param nomePrato nome do prato
     * @param observacoes observações especiais (ex: sem cebola, extra alho)
     */
    public PedidoComida(int id, String cliente, double preco, String nomePrato, String observacoes) {
        super(id, cliente, preco);
        this.nomePrato = nomePrato;
        this.observacoes = observacoes;
    }

    /**
     * Obtém o nome do prato
     * @return nome do prato
     */
    public String getNomePrato() {
        return nomePrato;
    }

    /**
     * Obtém as observações do pedido
     * @return observações especiais
     */
    public String getObservacoes() {
        return observacoes;
    }

    @Override
    public String toString() {
        return "[COMIDA] " + super.toString() + " - Prato: " + nomePrato + 
               (observacoes != null && !observacoes.isEmpty() ? " (Obs: " + observacoes + ")" : "");
    }
}
