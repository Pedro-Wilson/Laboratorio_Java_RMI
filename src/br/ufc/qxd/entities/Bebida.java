package br.ufc.qxd.entities;

import java.io.Serializable;

/**
 * Representa uma bebida no cardápio do restaurante
 * Usada para facilitar buscas e gerenciamento de itens disponíveis
 */
public class Bebida implements Serializable {
    private static final long serialVersionUID = 1L;

    private String nome;
    private String descricao;
    private double preco;
    private int volumeML;

    /**
     * Construtor da bebida
     * @param nome nome da bebida
     * @param descricao descrição da bebida
     * @param preco preço em reais
     * @param volumeML volume padrão em mililitros
     */
    public Bebida(String nome, String descricao, double preco, int volumeML) {
        this.nome = nome;
        this.descricao = descricao;
        this.preco = preco;
        this.volumeML = volumeML;
    }

    /**
     * Obtém o nome da bebida
     * @return nome da bebida
     */
    public String getNome() {
        return nome;
    }

    /**
     * Obtém a descrição da bebida
     * @return descrição da bebida
     */
    public String getDescricao() {
        return descricao;
    }

    /**
     * Obtém o preço da bebida
     * @return preço em reais
     */
    public double getPreco() {
        return preco;
    }

    /**
     * Obtém o volume padrão da bebida
     * @return volume em mililitros
     */
    public int getVolumeML() {
        return volumeML;
    }

    @Override
    public String toString() {
        return nome + " - " + descricao + " (R$" + String.format("%.2f", preco) + " / " + volumeML + "ml)";
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (obj == null || getClass() != obj.getClass()) return false;
        Bebida bebida = (Bebida) obj;
        return nome.equalsIgnoreCase(bebida.nome);
    }

    @Override
    public int hashCode() {
        return nome.hashCode();
    }
}
