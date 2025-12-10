package br.ufc.qxd.server;

import java.rmi.RemoteException;
import java.rmi.server.UnicastRemoteObject;
import java.util.HashMap;
import java.util.Map;

import br.ufc.qxd.entities.Pedido;
import br.ufc.qxd.remote.AvaliadorRemote;

public class AvaliadorImpl extends UnicastRemoteObject implements AvaliadorRemote {

    private static final long serialVersionUID = 1L;

    private final Map<Integer, Integer> notas;
    private final Map<Integer, String> comentarios;

    protected AvaliadorImpl() throws RemoteException {
        super();
        this.notas = new HashMap<>();
        this.comentarios = new HashMap<>();
    }

    @Override
    public boolean avaliarPedido(int idPedido, int nota, String comentario) throws RemoteException {
        if (idPedido <= 0) return false;
        notas.put(idPedido, nota);
        comentarios.put(idPedido, comentario == null ? "" : comentario);
        System.out.println("[AVALIADOR] Pedido " + idPedido + " avaliado com nota " + nota);
        return true;
    }

    @Override
    public Pedido obterAvaliacao(int idPedido) throws RemoteException {
        // Retorna apenas um objeto Pedido com os campos de avaliação preenchidos
        // Implementação simples: cria um PedidoComida placeholder
        if (!notas.containsKey(idPedido)) return null;
        int nota = notas.get(idPedido);
        String comentario = comentarios.getOrDefault(idPedido, "");
        Pedido p = new br.ufc.qxd.entities.PedidoComida(idPedido, "Cliente-Desconhecido", 0.0, "Item Avaliado", "");
        p.avaliar(nota, comentario);
        return p;
    }

    @Override
    public double obterMediaAvaliacoes() throws RemoteException {
        if (notas.isEmpty()) return 0.0;
        double s = 0;
        for (int v : notas.values()) s += v;
        return s / notas.size();
    }

    @Override
    public int obterQuantidadeAvaliacoes() throws RemoteException {
        return notas.size();
    }

    @Override
    public String obterMelhorComentario() throws RemoteException {
        int bestId = -1;
        int bestNota = Integer.MIN_VALUE;
        for (Map.Entry<Integer, Integer> e : notas.entrySet()) {
            if (e.getValue() > bestNota) {
                bestNota = e.getValue();
                bestId = e.getKey();
            }
        }
        if (bestId == -1) return null;
        return comentarios.get(bestId);
    }

    @Override
    public boolean pedidoJaAvaliado(int idPedido) throws RemoteException {
        return notas.containsKey(idPedido);
    }
}
