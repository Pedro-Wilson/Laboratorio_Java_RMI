package br.ufc.qxd.server;

import java.rmi.RemoteException;
import java.rmi.server.UnicastRemoteObject;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.atomic.AtomicInteger;

import br.ufc.qxd.entities.Bebida;
import br.ufc.qxd.entities.Pedido;
import br.ufc.qxd.entities.PedidoBebida;
import br.ufc.qxd.entities.PedidoComida;
import br.ufc.qxd.entities.PedidoSobremesa;
import br.ufc.qxd.entities.Sobremesa;
import br.ufc.qxd.remote.RestauranteRemote;

/**
 * Implementação do serviço remoto de Restaurante
 * Estende UnicastRemoteObject e implementa RestauranteRemote
 */
public class RestauranteImpl extends UnicastRemoteObject implements RestauranteRemote {
    private static final long serialVersionUID = 1L;
    
    // Gerador de IDs para pedidos
    private static AtomicInteger pedidoCounter = new AtomicInteger(1000);
    
    // Armazenamento de pedidos (chave: ID, valor: Pedido)
    private Map<Integer, Object> pedidos;
    
    // Cardápio disponível
    private Bebida[] cardapioBebidas;
    private Sobremesa[] cardapioSobremesas;
    private String[] cardapioComidas;
    
    /**
     * Construtor do RestauranteImpl
     * Inicializa o cardápio e repositório de pedidos
     * @throws RemoteException se houver erro na criação do objeto remoto
     */
    public RestauranteImpl() throws RemoteException {
        super();
        this.pedidos = new HashMap<>();
        inicializarCardapio();
    }
    
    /**
     * Inicializa o cardápio com bebidas e sobremesas padrão
     */
    private void inicializarCardapio() {
        // Cardápio de comidas
        this.cardapioComidas = new String[] {
            "Moqueca de Peixe - Prato típico baiano com peixe fresco (R$35,00)",
            "Feijoada Completa - Tradicional prato brasileiro com acompanhamentos (R$38,00)",
            "Bife à Parmegiana - Carne macia empanada com molho de tomate (R$42,00)",
            "Lasanha à Bolonhesa - Lasanha caseira com molho de carne (R$28,00)",
            "Peixe Grelhado - Peixe fresco grelhado com limão (R$40,00)",
            "Frango à Parmegiana - Peito de frango macio com queijo derretido (R$32,00)",
            "Acarajé - Bolinha frita de massa de feijão com camarão (R$12,00)",
            "Pastel de Queijo - Massa crocante recheada com queijo (R$8,00)"
        };
        
        // Cardápio de bebidas
        this.cardapioBebidas = new Bebida[] {
            new Bebida("Refrigerante Cola", "Refrigerante gelado sabor cola", 5.00, 350),
            new Bebida("Suco Natural Laranja", "Suco natural de laranja fresco", 7.50, 300),
            new Bebida("Água com Gás", "Água mineral com gás", 3.00, 400),
            new Bebida("Chá Gelado", "Chá gelado sabor limão", 4.00, 300),
            new Bebida("Café Espresso", "Café expresso quente", 3.50, 100)
        };
        
        // Cardápio de sobremesas
        this.cardapioSobremesas = new Sobremesa[] {
            new Sobremesa("Pudim de Leite Condensado", "Pudim tradicional de leite condensado", 8.00, true),
            new Sobremesa("Brownie Chocolate", "Brownie caseiro com chocolate belga", 12.00, true),
            new Sobremesa("Pavê de Chocolate", "Pavê com camadas de chocolate e calda", 10.00, true),
            new Sobremesa("Sorvete Baunilha", "Sorvete artesanal sabor baunilha", 9.00, true),
            new Sobremesa("Mousse de Frutas Vermelhas", "Mousse leve de frutas vermelhas", 11.00, false)
        };
    }
    
    /**
     * Realiza um pedido de comida
     */
    @Override
    public PedidoComida pedirComida(String nomeCliente, String nomePrato, double preco, String observacoes) 
            throws RemoteException {
        int idPedido = gerarIdPedido();
        PedidoComida pedido = new PedidoComida(idPedido, nomeCliente, preco, nomePrato, observacoes);
        this.pedidos.put(idPedido, pedido);
        
        System.out.println("[RESTAURANTE] Pedido de comida recebido: " + pedido);
        return pedido;
    }
    
    /**
     * Realiza um pedido de bebida
     */
    @Override
    public PedidoBebida pedirBebida(String nomeCliente, String nomeBebida, double preco, int volumeMl) 
            throws RemoteException {
        int idPedido = gerarIdPedido();
        PedidoBebida pedido = new PedidoBebida(idPedido, nomeCliente, preco, nomeBebida, volumeMl);
        this.pedidos.put(idPedido, pedido);
        
        System.out.println("[RESTAURANTE] Pedido de bebida recebido: " + pedido);
        return pedido;
    }
    
    /**
     * Realiza um pedido de sobremesa
     */
    @Override
    public PedidoSobremesa pedirSobremesa(String nomeCliente, String nomeSobremesa, double preco, boolean contemLactose) 
            throws RemoteException {
        int idPedido = gerarIdPedido();
        PedidoSobremesa pedido = new PedidoSobremesa(idPedido, nomeCliente, preco, nomeSobremesa, contemLactose);
        this.pedidos.put(idPedido, pedido);
        
        System.out.println("[RESTAURANTE] Pedido de sobremesa recebido: " + pedido);
        return pedido;
    }
    
    /**
     * Realiza um pedido de comida por ID
     */
    @Override
    public PedidoComida pedirComidaPorId(String nomeCliente, int idPrato, String observacao) throws RemoteException {
        if (idPrato < 0 || idPrato >= cardapioComidas.length) {
            throw new RemoteException("ID do prato inválido.");
        }
        String nomePrato = cardapioComidas[idPrato];
        double preco = extrairPreco(nomePrato);
        PedidoComida pedido = new PedidoComida(gerarIdPedido(), nomeCliente, preco, nomePrato, observacao);
        pedido.setStatus("Recebido");
        pedidos.put(pedido.getIdPedido(), pedido);

        // Loga o pedido no console do servidor
        System.out.println("[MENU RESTAURANTE] Novo pedido recebido:");
        System.out.println("  Cliente: " + nomeCliente);
        System.out.println("  Prato: " + nomePrato);
        System.out.println("  Observação: " + observacao);

        // Inicia o timer para atualizar o status do pedido
        iniciarTimerPedido(pedido);

        return pedido;
    }

    /**
     * Realiza um pedido de comida por ID
     */
    @Override
    public PedidoComida pedirComidaPorId(String nomeCliente, int idPrato) throws RemoteException {
        return pedirComidaPorId(nomeCliente, idPrato, ""); // Chama a versão com observação, passando uma string vazia
    }

    /**
     * Realiza um pedido de bebida por ID
     */
    @Override
    public PedidoBebida pedirBebidaPorId(String nomeCliente, int idBebida) throws RemoteException {
        if (idBebida < 0 || idBebida >= cardapioBebidas.length) {
            throw new RemoteException("ID da bebida inválido.");
        }
        Bebida bebida = cardapioBebidas[idBebida];
        PedidoBebida pedido = new PedidoBebida(gerarIdPedido(), nomeCliente, bebida.getPreco(), bebida.getNome(), bebida.getVolumeML());
        pedidos.put(pedido.getIdPedido(), pedido);

        // Loga o pedido no console do servidor
        System.out.println("[MENU RESTAURANTE] Novo pedido de bebida recebido:");
        System.out.println("  Cliente: " + nomeCliente);
        System.out.println("  Bebida: " + bebida.getNome());
        System.out.println("  Volume: " + bebida.getVolumeML() + "ml");

        // Inicia o timer para atualizar o status do pedido
        iniciarTimerPedido(pedido);

        return pedido;
    }

    /**
     * Realiza um pedido de sobremesa por ID
     */
    @Override
    public PedidoSobremesa pedirSobremesaPorId(String nomeCliente, int idSobremesa) throws RemoteException {
        if (idSobremesa < 0 || idSobremesa >= cardapioSobremesas.length) {
            throw new RemoteException("ID da sobremesa inválido.");
        }
        Sobremesa sobremesa = cardapioSobremesas[idSobremesa];
        PedidoSobremesa pedido = new PedidoSobremesa(gerarIdPedido(), nomeCliente, sobremesa.getPreco(), sobremesa.getNome(), sobremesa.isTemLactose());
        pedidos.put(pedido.getIdPedido(), pedido);

        // Loga o pedido no console do servidor
        System.out.println("[MENU RESTAURANTE] Novo pedido de sobremesa recebido:");
        System.out.println("  Cliente: " + nomeCliente);
        System.out.println("  Sobremesa: " + sobremesa.getNome());
        System.out.println("  Contém lactose: " + (sobremesa.isTemLactose() ? "Sim" : "Não"));

        // Inicia o timer para atualizar o status do pedido
        iniciarTimerPedido(pedido);

        return pedido;
    }

    /**
     * Retorna o cardápio de bebidas
     */
    @Override
    public Bebida[] obterCardapioBebidas() throws RemoteException {
        System.out.println("[RESTAURANTE] Cardápio de bebidas solicitado");
        return this.cardapioBebidas;
    }
    
    /**
     * Retorna o cardápio de comidas
     */
    @Override
    public String[] obterCardapioComidas() throws RemoteException {
        System.out.println("[RESTAURANTE] Cardápio de comidas solicitado");
        return this.cardapioComidas;
    }
    
    /**
     * Retorna o cardápio de sobremesas
     */
    @Override
    public Sobremesa[] obterCardapioSobremesas() throws RemoteException {
        System.out.println("[RESTAURANTE] Cardápio de sobremesas solicitado");
        return this.cardapioSobremesas;
    }
    
    /**
     * Consulta o status de um pedido
     */
    @Override
    public String consultarPedido(int idPedido) throws RemoteException {
        Pedido pedido = (Pedido) pedidos.get(idPedido);
        if (pedido != null) {
            System.out.println("[RESTAURANTE] Consulta de pedido #" + idPedido);
            return "Pedido #" + idPedido + " - " + pedido.getStatus();
        }
        return "Pedido #" + idPedido + " - Não encontrado";
    }
    
    /**
     * Obtém detalhes completos de um pedido
     */
    @Override
    public Object obterDetalhePedido(int idPedido) throws RemoteException {
        Object pedido = this.pedidos.get(idPedido);
        if (pedido != null) {
            System.out.println("[RESTAURANTE] Detalhes do pedido #" + idPedido + " solicitados");
        }
        return pedido;
    }
    
    /**
     * Gera um novo ID único para pedido
     */
    private synchronized int gerarIdPedido() {
        return pedidoCounter.getAndIncrement();
    }
    
    /**
     * Retorna informações do servidor
     */
    public String obterInfo() {
        return "RestauranteImpl - Total de pedidos: " + this.pedidos.size();
    }

    /**
     * Lista todos os pedidos com seus status
     * @return String com detalhes de todos os pedidos
     * @throws RemoteException se houver erro na comunicação
     */
    @Override
    public String listarPedidos() throws RemoteException {
        StringBuilder sb = new StringBuilder();
        sb.append("\n╔══════════════════════════════════════════════════════════╗\n");
        sb.append("║                 LISTA DE PEDIDOS                 ║\n");
        sb.append("╚══════════════════════════════════════════════════════════╝\n");

        for (Object pedido : pedidos.values()) {
            sb.append(pedido.toString()).append("\n");
        }

        return sb.toString();
    }

    /**
     * Atualiza o status de um pedido
     * @param idPedido ID do pedido a ser atualizado
     * @param novoStatus Novo status do pedido
     * @throws RemoteException se o pedido não for encontrado
     */
    @Override
    public boolean atualizarStatusPedido(int idPedido, String novoStatus) throws RemoteException {
        Object pedido = pedidos.get(idPedido);
        if (pedido == null) {
            return false;
        }

        if (pedido instanceof Pedido) {
            ((Pedido) pedido).setStatus(novoStatus);
            System.out.println("[RESTAURANTE] Status do pedido #" + idPedido + " atualizado para: " + novoStatus);
            return true;
        }
        return false;
    }

    /**
     * Exibe o menu do restaurante para visualizar pedidos em tempo real.
     */
    public void exibirMenuRestaurante() {
        new Thread(() -> {
            try {
                while (true) {
                    System.out.println("\n╔══════════════════════════════════════════════════════════╗");
                    System.out.println("║                  MENU DO RESTAURANTE                   ║");
                    System.out.println("╠══════════════════════════════════════════════════════════╣");

                    if (pedidos.isEmpty()) {
                        System.out.println("║ Nenhum pedido recebido até o momento.                  ║");
                    } else {
                        for (Object pedido : pedidos.values()) {
                            System.out.println("║ " + pedido.toString());
                        }
                    }

                    System.out.println("╚══════════════════════════════════════════════════════════╝\n");
                    Thread.sleep(5000); // Atualiza a cada 5 segundos
                }
            } catch (InterruptedException e) {
                System.err.println("Erro no menu do restaurante: " + e.getMessage());
            }
        }).start();
    }

    private double extrairPreco(String descricao) {
        // Ajusta a expressão regular para capturar o preço no formato correto
        String precoStr = descricao.replaceAll(".*\\(R\\$(\\d+,\\d{2})\\).*", "$1");
        // Substitui a vírgula por ponto para conversão
        precoStr = precoStr.replace(",", ".");
        return Double.parseDouble(precoStr);
    }

    private void iniciarTimerPedido(Pedido pedido) {
        new Thread(() -> {
            try {
                // Tempo de preparação: 10 segundos
                Thread.sleep(10000);
                pedido.setStatus("Finalizado");
                System.out.println("[MENU RESTAURANTE] Pedido #" + pedido.getIdPedido() + " finalizado.");

                // Tempo para sair para entrega: 3 segundos
                Thread.sleep(3000);
                pedido.setStatus("A caminho");
                System.out.println("[MENU RESTAURANTE] Pedido #" + pedido.getIdPedido() + " está a caminho.");

                // Tempo para chegar na porta: 5 segundos
                Thread.sleep(5000);
                pedido.setStatus("Em sua porta");
                System.out.println("[MENU RESTAURANTE] Pedido #" + pedido.getIdPedido() + " está em sua porta.");
            } catch (InterruptedException e) {
                System.err.println("Erro no timer do pedido: " + e.getMessage());
            }
        }).start();
    }

    /**
     * Avalia um pedido realizado
     * @param idPedido ID do pedido a ser avaliado
     * @param nota Nota de 1 a 5 para o pedido
     * @param comentario Comentário adicional do cliente
     * @return true se a avaliação foi registrada com sucesso, false caso contrário
     * @throws RemoteException se houver erro na comunicação
     */
    @Override
    public boolean avaliarPedido(int idPedido, int nota, String comentario) throws RemoteException {
        Pedido pedido = (Pedido) pedidos.get(idPedido);
        if (pedido == null) {
            return false;
        }

        long tempoEntrega = System.currentTimeMillis() - pedido.getTempoCriacao();
        System.out.println("[MENU RESTAURANTE] Avaliação recebida:");
        System.out.println("  Cliente: " + pedido.getNomeCliente());
        System.out.println("  Pedido: " + pedido);
        System.out.println("  Tempo de entrega: " + (tempoEntrega / 1000) + " segundos");
        System.out.println("  Nota: " + nota);
        System.out.println("  Comentário: " + comentario);

        return true;
    }
}
