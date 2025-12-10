package br.ufc.qxd.entities;

/**
 * Representa um pedido de sobremesa
 * Estende Pedido com informações específicas de sobremesas e alergênios
 */
public class PedidoSobremesa extends Pedido {
    private static final long serialVersionUID = 1L;

    private String nomeSobremesa;
    private boolean contemLactose;

    /**
     * Construtor do pedido de sobremesa
     * @param id identificador único do pedido
     * @param cliente nome do cliente
     * @param preco preço da sobremesa
     * @param nomeSobremesa nome da sobremesa
     * @param contemLactose indica se a sobremesa contém lactose
     */
    public PedidoSobremesa(int id, String cliente, double preco, String nomeSobremesa, boolean contemLactose) {
        super(id, cliente, preco);
        this.nomeSobremesa = nomeSobremesa;
        this.contemLactose = contemLactose;
    }

    /**
     * Obtém o nome da sobremesa
     * @return nome da sobremesa
     */
    public String getNomeSobremesa() {
        return nomeSobremesa;
    }

    /**
     * Verifica se a sobremesa contém lactose
     * @return true se contém lactose, false caso contrário
     */
    public boolean isContemLactose() {
        return contemLactose;
    }

    @Override
    public String toString() {
        return "[SOBREMESA] " + super.toString() + " - Sobremesa: " + nomeSobremesa + 
               (contemLactose ? " (⚠️ com lactose)" : " (sem lactose)");
    }
}
