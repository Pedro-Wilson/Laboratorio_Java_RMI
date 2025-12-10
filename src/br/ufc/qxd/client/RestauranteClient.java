package br.ufc.qxd.client;

import java.rmi.RemoteException;
import java.util.Scanner;

import br.ufc.qxd.entities.Bebida;
import br.ufc.qxd.entities.PedidoBebida;
import br.ufc.qxd.entities.PedidoComida;
import br.ufc.qxd.entities.PedidoSobremesa;
import br.ufc.qxd.entities.Sobremesa;
import br.ufc.qxd.remote.DispatcherRemote;
import br.ufc.qxd.remote.RestauranteRemote;
import br.ufc.qxd.util.RemoteObjectRef;
import br.ufc.qxd.protocol.ProtocolHandler;
import br.ufc.qxd.util.JsonUtil;

/**
 * Cliente RMI para o sistema de Restaurante
 * Realiza lookup de serviços remotos e chama métodos RMI
 */
public class RestauranteClient {
    
    // ANSI Colors for terminal
    private static final String GREEN = "\033[0;32m";
    private static final String YELLOW = "\033[1;33m";
    private static final String CYAN = "\033[0;36m";
    private static final String BLUE = "\033[0;34m";
    private static final String RED = "\033[0;31m";
    private static final String NC = "\033[0m"; // No Color
    
    private RestauranteRemote restaurante;
    private DispatcherRemote dispatcher;
    private Scanner scanner;
    private String nomeCliente;
    
    /**
     * Construtor do cliente
     */
    public RestauranteClient() {
        this.scanner = new Scanner(System.in);
    }
    
    /**
     * Método principal - entry point do cliente
     */
    public static void main(String[] args) {
        try {
            RestauranteClient cliente = new RestauranteClient();
            cliente.executar();
        } catch (Exception e) {
            System.err.println("Erro fatal no cliente: " + e.getMessage());
            e.printStackTrace();
            System.exit(1);
        }
    }
    
    /**
     * Executa o loop principal do cliente
     */
    private void executar() throws RemoteException {
        exibirBemVindo();
        
        if (!conectarServidor()) {
            System.err.println("Falha ao conectar ao servidor. Encerrando.");
            System.exit(1);
        }
        
        obterNomeCliente();
        
        while (true) {
            exibirMenu();
            int opcao = lerOpcao();
            
            if (!processarOpcao(opcao)) {
                break;
            }
        }
        
        encerrar();
    }
    
    /**
     * Exibe mensagem de boas-vindas
     */
    private void exibirBemVindo() {
        System.out.println("\n╔══════════════════════════════════════════════════════════╗");
        System.out.println("║        CLIENTE RMI - SISTEMA DE DELIVERY         ║");
        System.out.println("╚══════════════════════════════════════════════════════════╝\n");
        System.out.println("Protocolo: " + ProtocoloRMI.obterConfiguracao() + "\n");
    }
    
    /**
     * Conecta aos serviços remotos
     * @return true se conectado com sucesso
     */
    private boolean conectarServidor() {
        try {
            System.out.println("[*] " + ProtocoloRMI.MSG_CONECTANDO);
            
            // Busca o serviço de Restaurante
            this.restaurante = (RestauranteRemote) RemoteObjectRef.buscarServico(
                ProtocoloRMI.RESTAURANTE_SERVICE
            );
            System.out.println("✓ Serviço Restaurante localizado");
            
            // Busca o serviço de Dispatcher
            this.dispatcher = (DispatcherRemote) RemoteObjectRef.buscarServico(
                ProtocoloRMI.DISPATCHER_SERVICE
            );
            System.out.println("✓ Serviço Dispatcher localizado");
            
            System.out.println("✓ " + ProtocoloRMI.MSG_CONECTADO + "\n");
            return true;
            
        } catch (Exception e) {
            System.err.println("❌ " + ProtocoloRMI.MSG_ERRO_CONEXAO);
            System.err.println("   Erro: " + e.getMessage());
            return false;
        }
    }
    
    /**
     * Obtém o nome do cliente
     */
    private void obterNomeCliente() {
        System.out.print(CYAN + "\n━━ Digite seu nome: " + NC);
        this.nomeCliente = scanner.nextLine().trim();
        if (this.nomeCliente.isEmpty()) {
            this.nomeCliente = "Cliente Anônimo";
        }
        System.out.println(GREEN + "✓ Bem-vindo, " + this.nomeCliente + "!" + NC + "\n");
    }
    
    /**
     * Exibe o menu de opções
     */
    private void exibirMenu() {
        System.out.println();
        System.out.println(CYAN + "╔══════════════════════════════════════════════════════════╗" + NC);
        System.out.println(CYAN + "║" + NC + YELLOW + "                  MENU PRINCIPAL                 " + NC + CYAN + "║" + NC);
        System.out.println(CYAN + "╠══════════════════════════════════════════════════════════╣" + NC);
        System.out.println(CYAN + "║" + NC + " " + GREEN + "[PEDIDOS]" + NC);
        System.out.println(CYAN + "║" + NC + " " + YELLOW + "1." + NC + " Pedir Comida");
        System.out.println(CYAN + "║" + NC + " " + YELLOW + "2." + NC + " Pedir Bebida");
        System.out.println(CYAN + "║" + NC + " " + YELLOW + "3." + NC + " Pedir Sobremesa");
        System.out.println(CYAN + "║" + NC);
        System.out.println(CYAN + "║" + NC + " " + GREEN + "[CARDÁPIO]" + NC);
        System.out.println(CYAN + "║" + NC + " " + YELLOW + "4." + NC + " Ver Cardápio de Comidas");
        System.out.println(CYAN + "║" + NC + " " + YELLOW + "5." + NC + " Ver Cardápio de Bebidas");
        System.out.println(CYAN + "║" + NC + " " + YELLOW + "6." + NC + " Ver Cardápio de Sobremesas");
        System.out.println(CYAN + "║" + NC);
        System.out.println(CYAN + "║" + NC + " " + GREEN + "[CONSULTAS]" + NC);
        System.out.println(CYAN + "║" + NC + " " + YELLOW + "7." + NC + " Consultar Pedido");
        System.out.println(CYAN + "║" + NC + " " + GREEN + "[SISTEMA]" + NC);
        System.out.println(CYAN + "║" + NC + " " + RED + "11." + NC + " Sair");
        System.out.println(CYAN + "║" + NC + " " + GREEN + "[AVALIAÇÃO]" + NC);
        System.out.println(CYAN + "║" + NC + " " + YELLOW + "12." + NC + " Avaliar Pedido");
        System.out.println(CYAN + "╚══════════════════════════════════════════════════════════╝" + NC);
        System.out.print(BLUE + "➜ Escolha uma opção: " + NC);
    }
    
    /**
     * Lê a opção do usuário
     * @return opção escolhida
     */
    private int lerOpcao() {
        try {
            return Integer.parseInt(scanner.nextLine().trim());
        } catch (NumberFormatException e) {
            return -1;
        }
    }
    
    /**
     * Processa a opção escolhida
     * @param opcao opção do menu
     * @return false se deve encerrar
     */
    private boolean processarOpcao(int opcao) throws RemoteException {
        switch (opcao) {
            case 1:
                pedirComida();
                break;
            case 2:
                pedirBebida();
                break;
            case 3:
                pedirSobremesa();
                break;
            case 4:
                verCardapioComidas();
                break;
            case 5:
                verCardapioBebidas();
                break;
            case 6:
                verCardapioSobremesas();
                break;
            case 7:
                consultarPedido();
                break;
            case 10:
                testarDoOperation();
                break;
            case 11:
                return false;
            case 12:
                avaliarPedido();
                break;
            default:
                System.out.println(RED + "Opção inválida!" + NC + "\n");
        }
        return true;
    }

    private void testarDoOperation() {
        try {
            System.out.println(CYAN + "\n═══════════════════════════════════════════════════════════" + NC);
            System.out.println(YELLOW + "  🧪 TESTE DO PROTOCOLO - doOperation" + NC);
            System.out.println(CYAN + "═══════════════════════════════════════════════════════════" + NC);
            System.out.println(BLUE + "[*]" + NC + " Executando doOperation para obterCardapioBebidas...");
            
            byte[] reply = ProtocolHandler.doOperation("RestauranteService", "obterCardapioBebidas", null);
            String json = new String(reply);
            
            // Parse JSON and display nicely
            System.out.println(GREEN + "✓ Resposta recebida!" + NC);
            System.out.println(YELLOW + "\n📋 Formato JSON:" + NC);
            System.out.println(json);
            
            // Extract and display beverage items robustly using regex (captures quoted strings)
            if (json.contains("\"result\"")) {
                System.out.println(YELLOW + "\n🍹 Bebidas disponíveis:" + NC);
                int start = json.indexOf("\"result\":");
                int arrStart = json.indexOf('[', start);
                int arrEnd = json.indexOf(']', arrStart);
                if (arrStart >= 0 && arrEnd > arrStart) {
                    String resultPart = json.substring(arrStart + 1, arrEnd);
                    java.util.List<String> items = new java.util.ArrayList<>();
                    StringBuilder cur = new StringBuilder();
                    boolean inQuotes = false;
                    for (int i = 0; i < resultPart.length(); i++) {
                        char c = resultPart.charAt(i);
                        if (c == '"') {
                            if (inQuotes) {
                                // end of quoted string
                                items.add(cur.toString());
                                cur.setLength(0);
                                inQuotes = false;
                            } else {
                                // start of quoted string
                                inQuotes = true;
                            }
                        } else if (inQuotes) {
                            if (c == '\\' && i + 1 < resultPart.length()) {
                                // handle escaped character like \" or \\ 
                                i++;
                                cur.append(resultPart.charAt(i));
                            } else {
                                cur.append(c);
                            }
                        }
                    }
                    int idx = 1;
                    for (String item : items) {
                        System.out.println(GREEN + "  " + (idx++) + "." + NC + " " + item);
                    }
                }
            }
            System.out.println();
        } catch (Exception e) {
            System.err.println(RED + "✗ Erro no doOperation: " + NC + e.getMessage() + "\n");
        }
    }
    
    /**
     * Realiza pedido de comida
     */
    private void pedirComida() throws RemoteException {
        System.out.println(CYAN + "\n━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━" + NC);
        System.out.println(YELLOW + "  PEDIR COMIDA" + NC);
        System.out.println(CYAN + "━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━" + NC);
        
        System.out.print(BLUE + "ID do prato: " + NC);
        int idPrato = lerInt();

        System.out.print(BLUE + "Observação (opcional): " + NC);
        String observacao = scanner.nextLine().trim();

        PedidoComida pedido = this.restaurante.pedirComidaPorId(nomeCliente, idPrato, observacao);
        System.out.println(GREEN + "\n✓ Pedido realizado com sucesso!" + NC);
        System.out.println(YELLOW + "  → " + NC + pedido + "\n");
    }

    /**
     * Realiza pedido de bebida
     */
    private void pedirBebida() throws RemoteException {
        System.out.println(CYAN + "\n━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━" + NC);
        System.out.println(YELLOW + "  PEDIR BEBIDA" + NC);
        System.out.println(CYAN + "━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━" + NC);
        System.out.print(BLUE + "ID da bebida: " + NC);
        int idBebida = lerInt();

        PedidoBebida pedido = this.restaurante.pedirBebidaPorId(nomeCliente, idBebida);
        System.out.println(GREEN + "\n✓ Pedido realizado com sucesso!" + NC);
        System.out.println(YELLOW + "  → " + NC + pedido + "\n");
    }

    /**
     * Realiza pedido de sobremesa
     */
    private void pedirSobremesa() throws RemoteException {
        System.out.println(CYAN + "\n━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━" + NC);
        System.out.println(YELLOW + "  PEDIR SOBREMESA" + NC);
        System.out.println(CYAN + "━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━" + NC);
        System.out.print(BLUE + "ID da sobremesa: " + NC);
        int idSobremesa = lerInt();

        PedidoSobremesa pedido = this.restaurante.pedirSobremesaPorId(nomeCliente, idSobremesa);
        System.out.println(GREEN + "\n✓ Pedido realizado com sucesso!" + NC);
        System.out.println(YELLOW + "  → " + NC + pedido + "\n");
    }
    
    /**
     * Exibe o cardápio de bebidas
     */
    private void verCardapioBebidas() throws RemoteException {
        System.out.println(CYAN + "\n╔══════════════════════════════════════════════════════════╗" + NC);
        System.out.println(CYAN + "║" + NC + YELLOW + "              🍹 CARDÁPIO - BEBIDAS 🍹              " + NC + CYAN + "║" + NC);
        System.out.println(CYAN + "╚══════════════════════════════════════════════════════════╝" + NC);
        
        Bebida[] bebidas = this.restaurante.obterCardapioBebidas();
        for (int i = 0; i < bebidas.length; i++) {
            System.out.println(YELLOW + "[" + (i + 1) + "]" + NC + " " + bebidas[i]);
        }
        System.out.println();
    }

    /**
     * Exibe o cardápio de comidas
     */
    private void verCardapioComidas() throws RemoteException {
        System.out.println(CYAN + "\n╔══════════════════════════════════════════════════════════╗" + NC);
        System.out.println(CYAN + "║" + NC + YELLOW + "              🍝 CARDÁPIO - COMIDAS 🍝              " + NC + CYAN + "║" + NC);
        System.out.println(CYAN + "╚══════════════════════════════════════════════════════════╝" + NC);

        String[] comidas = this.restaurante.obterCardapioComidas();
        for (int i = 0; i < comidas.length; i++) {
            System.out.println(YELLOW + "[" + (i + 1) + "]" + NC + " " + comidas[i]);
        }
        System.out.println();
    }
    
    /**
     * Exibe o cardápio de sobremesas
     */
    private void verCardapioSobremesas() throws RemoteException {
        System.out.println(CYAN + "\n╔══════════════════════════════════════════════════════════╗" + NC);
        System.out.println(CYAN + "║" + NC + YELLOW + "            🍰 CARDÁPIO - SOBREMESAS 🍰            " + NC + CYAN + "║" + NC);
        System.out.println(CYAN + "╚══════════════════════════════════════════════════════════╝" + NC);
        
        Sobremesa[] sobremesas = this.restaurante.obterCardapioSobremesas();
        for (int i = 0; i < sobremesas.length; i++) {
            System.out.println(YELLOW + "[" + (i + 1) + "]" + NC + " " + sobremesas[i]);
        }
        System.out.println();
    }
    
    /**
     * Consulta um pedido
     */
    private void consultarPedido() throws RemoteException {
        System.out.println(CYAN + "\n━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━" + NC);
        System.out.println(YELLOW + "  📦 CONSULTAR PEDIDO" + NC);
        System.out.println(CYAN + "━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━" + NC);
        System.out.print(BLUE + "ID do pedido: " + NC);
        int id = lerInt();
        String status = this.restaurante.consultarPedido(id);
        System.out.println(YELLOW + "Status: " + NC + GREEN + status + NC + "\n");
    }
    
    /**
     * Exibe quantidade de pedidos pendentes
     */
    private void verPedidosPendentes() throws RemoteException {
        int quantidade = this.dispatcher.obterQuantidadePedidosPendentes();
        System.out.println(CYAN + "\n╔══════════════════════════════════════════════════════════╗" + NC);
        System.out.println(CYAN + "║" + NC + YELLOW + "              📊 PEDIDOS PENDENTES 📊              " + NC + CYAN + "║" + NC);
        System.out.println(CYAN + "╠══════════════════════════════════════════════════════════╣" + NC);
        System.out.println(CYAN + "║" + NC + " " + GREEN + "Total de pedidos em processamento:" + NC + YELLOW + " " + quantidade + NC);
        System.out.println(CYAN + "╚══════════════════════════════════════════════════════════╝" + NC + "\n");
    }
    
    /**
     * Lista todos os pedidos
     */
    private void listarPedidos() throws RemoteException {
        System.out.println(CYAN + "\n━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━" + NC);
        System.out.println(YELLOW + "  📋 LISTAR PEDIDOS" + NC);
        System.out.println(CYAN + "━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━" + NC);

        String pedidos = this.restaurante.listarPedidos();
        System.out.println(YELLOW + "Pedidos:" + NC);
        System.out.println(GREEN + pedidos + NC + "\n");
    }

    /**
     * Atualiza o status de um pedido
     */
    private void atualizarStatusPedido() throws RemoteException {
        System.out.println(CYAN + "\n━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━" + NC);
        System.out.println(YELLOW + "  🔄 ATUALIZAR STATUS DO PEDIDO" + NC);
        System.out.println(CYAN + "━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━" + NC);

        System.out.print(BLUE + "ID do pedido: " + NC);
        int idPedido = lerInt();

        System.out.print(BLUE + "Novo status: " + NC);
        String novoStatus = scanner.nextLine().trim();

        boolean sucesso = this.restaurante.atualizarStatusPedido(idPedido, novoStatus);
        if (sucesso) {
            System.out.println(GREEN + "\n✓ Status atualizado com sucesso!" + NC);
        } else {
            System.out.println(RED + "\n✗ Falha ao atualizar o status." + NC);
        }
    }
    
    /**
     * Avalia um pedido
     */
    private void avaliarPedido() throws RemoteException {
        System.out.println(CYAN + "\n━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━" + NC);
        System.out.println(YELLOW + "  ⭐ AVALIAR PEDIDO" + NC);
        System.out.println(CYAN + "━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━" + NC);

        System.out.print(BLUE + "ID do pedido: " + NC);
        int idPedido = lerInt();

        System.out.print(BLUE + "Nota (1 a 5): " + NC);
        int nota = lerInt();

        System.out.print(BLUE + "Comentário: " + NC);
        String comentario = scanner.nextLine().trim();

        boolean sucesso = this.restaurante.avaliarPedido(idPedido, nota, comentario);
        if (sucesso) {
            System.out.println(GREEN + "\n✓ Avaliação registrada com sucesso!" + NC);
        } else {
            System.out.println(RED + "\n✗ Falha ao registrar a avaliação. Verifique o ID do pedido." + NC);
        }
    }
    
    /**
     * Lê um valor double do usuário
     * @return valor lido ou 0.0
     */
    private double lerDouble() {
        try {
            return Double.parseDouble(scanner.nextLine().trim());
        } catch (NumberFormatException e) {
            return 0.0;
        }
    }
    
    /**
     * Lê um valor int do usuário
     * @return valor lido ou 0
     */
    private int lerInt() {
        try {
            return Integer.parseInt(scanner.nextLine().trim());
        } catch (NumberFormatException e) {
            return 0;
        }
    }
    
    /**
     * Encerra o cliente
     */
    private void encerrar() {
        System.out.println(CYAN + "\n╔══════════════════════════════════════════════════════════╗" + NC);
        System.out.println(CYAN + "║" + NC + GREEN + "       👋 Obrigado por usar nosso serviço! 👋        " + NC + CYAN + "║" + NC);
        System.out.println(CYAN + "╚══════════════════════════════════════════════════════════╝" + NC + "\n");
        scanner.close();
    }
}
