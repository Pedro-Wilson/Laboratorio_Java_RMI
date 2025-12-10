package br.ufc.qxd.entities;

import java.io.Serializable;

/**
 * Interface para avaliação de pedidos
 * Define contrato para avaliar pedidos com nota e comentário
 */
public interface Avaliavel extends Serializable {
    /**
     * Avalia o pedido com uma nota e comentário
     * @param nota nota da avaliação (0-5)
     * @param comentario comentário do cliente
     */
    void avaliar(int nota, String comentario);

    /**
     * Obtém a nota da avaliação
     * @return nota do pedido
     */
    int getNota();

    /**
     * Obtém o comentário da avaliação
     * @return comentário do pedido
     */
    String getComentario();
}
