package br.ufc.qxd.server;

import java.rmi.RemoteException;
import java.rmi.registry.LocateRegistry;
import java.rmi.registry.Registry;

/**
 * Servidor RMI Principal
 * Responsável por inicializar o RMI Registry (se necessário) e registrar os serviços remotos
 * 
 * Execução:
 *   1. Primeiro inicie o RMI Registry: rmiregistry 1099
 *   2. Depois execute este servidor: java br.ufc.qxd.server.RestauranteServer
 */
public class RestauranteServer {
    
    // Nomes dos serviços no Registry
    private static final String RESTAURANTE_SERVICE = "RestauranteService";
    private static final String DISPATCHER_SERVICE = "DispatcherService";
    private static final String AVALIADOR_SERVICE = "AvaliadorService";
    private static final int REGISTRY_PORT = 1099;
    
    public static void main(String[] args) {
        try {
            System.out.println("╔════════════════════════════════════════════════════════════╗");
            System.out.println("║          INICIANDO SERVIDOR RMI - RESTAURANTE              ║");
            System.out.println("╚════════════════════════════════════════════════════════════╝\n");
            
            // Obtém referência ao Registry
            Registry registry = obterRegistry();
            
            // Cria e registra a implementação do Restaurante
            System.out.println("[*] Criando instância de RestauranteImpl...");
            RestauranteImpl restaurante = new RestauranteImpl();
            registry.rebind(RESTAURANTE_SERVICE, restaurante);
            System.out.println("✓ RestauranteImpl registrado como '" + RESTAURANTE_SERVICE + "'");
            
            // Cria e registra a implementação do Dispatcher
            System.out.println("\n[*] Criando instância de DispatcherImpl...");
            DispatcherImpl dispatcher = new DispatcherImpl();
            registry.rebind(DISPATCHER_SERVICE, dispatcher);
            System.out.println("✓ DispatcherImpl registrado como '" + DISPATCHER_SERVICE + "'");

            // Cria e registra a implementação do Avaliador
            System.out.println("\n[*] Criando instância de AvaliadorImpl...");
            AvaliadorImpl avaliador = new AvaliadorImpl();
            registry.rebind(AVALIADOR_SERVICE, avaliador);
            System.out.println("✓ AvaliadorImpl registrado como '" + AVALIADOR_SERVICE + "'");
            
            // Exibe informações finais
            System.out.println("\n╔════════════════════════════════════════════════════════════╗");
            System.out.println("║              ✅ SERVIDOR INICIADO COM SUCESSO              ║");
            System.out.println("╚════════════════════════════════════════════════════════════╝");
            System.out.println("\n📊 SERVIÇOS REGISTRADOS:\n");
            System.out.println("   1. " + RESTAURANTE_SERVICE);
            System.out.println("      └─ Métodos: pedirComida, pedirBebida, pedirSobremesa,");
            System.out.println("                 consultarPedido, obterDetalhePedido");
            System.out.println("      └─ Cardápios: obterCardapioBebidas, obterCardapioSobremesas\n");
            
            System.out.println("   2. " + DISPATCHER_SERVICE);
            System.out.println("      └─ Métodos: despacharPedido, rastrearPedido,");
            System.out.println("                 registrarEntrega, obterDetalhesRastreamento");
            System.out.println("      └─ Utilitário: obterQuantidadePedidosPendentes\n");

            System.out.println("   3. " + AVALIADOR_SERVICE);
            System.out.println("      └─ Métodos: avaliarPedido, obterAvaliacao, obterMediaAvaliacoes");
            System.out.println("                 obterQuantidadeAvaliacoes, obterMelhorComentario, pedidoJaAvaliado\n");
            
            System.out.println("🔌 CONFIGURAÇÃO RMI:");
            System.out.println("   Host:     localhost");
            System.out.println("   Porta:    " + REGISTRY_PORT);
            System.out.println("   Registry: rmi://localhost:" + REGISTRY_PORT + "\n");
            
            System.out.println("⏳ Servidor aguardando conexões remotas...\n");
            
            // Mantém o servidor rodando
            Thread.currentThread().join();
            
        } catch (java.rmi.ConnectException e) {
            System.err.println("\n❌ ERRO: Não conseguiu conectar ao RMI Registry!");
            System.err.println("   Por favor, inicie o Registry primeiro:");
            System.err.println("   $ rmiregistry 1099");
            System.err.println("\n   Detalhes do erro: " + e.getMessage());
            System.exit(1);
        } catch (Exception e) {
            System.err.println("\n❌ ERRO AO INICIAR SERVIDOR: " + e.getMessage());
            e.printStackTrace();
            System.exit(1);
        }
    }
    
    /**
     * Obtém referência ao RMI Registry
     * Tenta conectar ao Registry existente na porta padrão
     * @return Registry localizado
     * @throws Exception se não conseguir localizar o Registry
     */
    private static Registry obterRegistry() throws Exception {
        try {
            // Tenta conectar ao Registry existente
            System.out.println("[*] Localizando RMI Registry em localhost:" + REGISTRY_PORT + "...");
            Registry registry = LocateRegistry.getRegistry("localhost", REGISTRY_PORT);
            
            // Valida a conexão tentando listar serviços
            registry.list();
            System.out.println("✓ Conectado ao RMI Registry existente");
            
            return registry;
        } catch (java.rmi.ConnectException e) {
            // Registry não está rodando
            throw new RemoteException(
                "RMI Registry não está rodando na porta " + REGISTRY_PORT
            );
        }
    }
}
