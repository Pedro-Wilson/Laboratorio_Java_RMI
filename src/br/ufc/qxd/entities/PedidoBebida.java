package br.ufc.qxd.entities;

/**
 * Representa um pedido de bebida
 * Estende Pedido com informações específicas de bebidas e volume
 */
public class PedidoBebida extends Pedido {
    private static final long serialVersionUID = 1L;

    private String nomeBebida;
    private int volumeMl;

    /**
     * Construtor do pedido de bebida
     * @param id identificador único do pedido
     * @param cliente nome do cliente
     * @param preco preço da bebida
     * @param nomeBebida nome da bebida
     * @param volumeMl volume em mililitros
     */
    public PedidoBebida(int id, String cliente, double preco, String nomeBebida, int volumeMl) {
        super(id, cliente, preco);
        this.nomeBebida = nomeBebida;
        this.volumeMl = volumeMl;
    }

    /**
     * Obtém o nome da bebida
     * @return nome da bebida
     */
    public String getNomeBebida() {
        return nomeBebida;
    }

    /**
     * Obtém o volume da bebida
     * @return volume em mililitros
     */
    public int getVolumeMl() {
        return volumeMl;
    }

    @Override
    public String toString() {
        return "[BEBIDA] " + super.toString() + " - Bebida: " + nomeBebida + " (" + volumeMl + "ml)";
    }
}
