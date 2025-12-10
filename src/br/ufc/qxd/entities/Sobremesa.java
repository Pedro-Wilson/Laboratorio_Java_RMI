package br.ufc.qxd.entities;

import java.io.Serializable;

/**
 * Representa uma sobremesa no cardápio do restaurante
 * Usada para facilitar buscas e gerenciamento de itens disponíveis
 */
public class Sobremesa implements Serializable {
    private static final long serialVersionUID = 1L;

    private String nome;
    private String descricao;
    private double preco;
    private boolean temLactose;

    /**
     * Construtor da sobremesa
     * @param nome nome da sobremesa
     * @param descricao descrição da sobremesa
     * @param preco preço em reais
     * @param temLactose indica se contém lactose
     */
    public Sobremesa(String nome, String descricao, double preco, boolean temLactose) {
        this.nome = nome;
        this.descricao = descricao;
        this.preco = preco;
        this.temLactose = temLactose;
    }

    /**
     * Obtém o nome da sobremesa
     * @return nome da sobremesa
     */
    public String getNome() {
        return nome;
    }

    /**
     * Obtém a descrição da sobremesa
     * @return descrição da sobremesa
     */
    public String getDescricao() {
        return descricao;
    }

    /**
     * Obtém o preço da sobremesa
     * @return preço em reais
     */
    public double getPreco() {
        return preco;
    }

    /**
     * Verifica se a sobremesa contém lactose
     * @return true se contém lactose, false caso contrário
     */
    public boolean isTemLactose() {
        return temLactose;
    }

    @Override
    public String toString() {
        return nome + " - " + descricao + " (R$" + String.format("%.2f", preco) + ")" + 
               (temLactose ? " ⚠️ contém lactose" : "");
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (obj == null || getClass() != obj.getClass()) return false;
        Sobremesa sobremesa = (Sobremesa) obj;
        return nome.equalsIgnoreCase(sobremesa.nome);
    }

    @Override
    public int hashCode() {
        return nome.hashCode();
    }
}
