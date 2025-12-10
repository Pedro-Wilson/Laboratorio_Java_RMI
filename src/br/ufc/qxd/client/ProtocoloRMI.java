package br.ufc.qxd.client;

/**
 * Constantes de protocolo e configuração para o cliente RMI
 * Define todos os nomes de serviços, hosts e portas usadas
 */
public class ProtocoloRMI {
    
    // Configurações de conexão
    public static final String REGISTRY_HOST = "localhost";
    public static final int REGISTRY_PORT = 1099;
    public static final String REGISTRY_URL = "rmi://" + REGISTRY_HOST + ":" + REGISTRY_PORT;
    
    // Nomes dos serviços registrados no Registry
    public static final String RESTAURANTE_SERVICE = "RestauranteService";
    public static final String DISPATCHER_SERVICE = "DispatcherService";
    public static final String AVALIADOR_SERVICE = "AvaliadorService";
    
    // URLs completas dos serviços
    public static final String RESTAURANTE_URL = REGISTRY_URL + "/" + RESTAURANTE_SERVICE;
    public static final String DISPATCHER_URL = REGISTRY_URL + "/" + DISPATCHER_SERVICE;
    public static final String AVALIADOR_URL = REGISTRY_URL + "/" + AVALIADOR_SERVICE;
    
    // Timeouts e configurações de retry
    public static final int CONNECTION_TIMEOUT = 5000;  // 5 segundos
    public static final int MAX_RETRIES = 3;
    public static final int RETRY_DELAY = 1000;  // 1 segundo
    
    // Mensagens padrão
    public static final String MSG_CONECTANDO = "Conectando ao servidor RMI...";
    public static final String MSG_CONECTADO = "Conectado com sucesso ao servidor!";
    public static final String MSG_ERRO_CONEXAO = "Erro ao conectar ao servidor. Verifique se o servidor está rodando.";
    public static final String MSG_ERRO_SERVICO = "Erro ao acessar o serviço remoto.";
    
    /**
     * Valida se a host está correta
     * @param host host a validar
     * @return true se válido
     */
    public static boolean isValidHost(String host) {
        return host != null && !host.trim().isEmpty();
    }
    
    /**
     * Valida se a porta está no intervalo válido
     * @param port porta a validar
     * @return true se válido
     */
    public static boolean isValidPort(int port) {
        return port > 0 && port < 65535;
    }
    
    /**
     * Retorna a configuração atual
     * @return string com detalhes da configuração
     */
    public static String obterConfiguracao() {
        return String.format(
            "RMI Protocolo:\n" +
            "  Host: %s\n" +
            "  Porta: %d\n" +
            "  URL: %s\n" +
            "  Serviços: %s, %s, %s",
            REGISTRY_HOST, REGISTRY_PORT, REGISTRY_URL,
            RESTAURANTE_SERVICE, DISPATCHER_SERVICE, AVALIADOR_SERVICE
        );
    }
}
