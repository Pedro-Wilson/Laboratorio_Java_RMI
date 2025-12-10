package br.ufc.qxd.util;

import java.rmi.Remote;
import java.rmi.registry.LocateRegistry;
import java.rmi.registry.Registry;
import java.rmi.RemoteException;

/**
 * Utilitário para gerenciar referências a objetos remotos
 * Facilita a busca e cache de referências RMI
 */
public class RemoteObjectRef {
    
    private static final String REGISTRY_HOST = "localhost";
    private static final int REGISTRY_PORT = 1099;
    
    /**
     * Localiza o registro RMI
     * @return Registry localizado
     * @throws RemoteException se não conseguir conectar ao Registry
     */
    public static Registry locateRegistry() throws RemoteException {
        try {
            return LocateRegistry.getRegistry(REGISTRY_HOST, REGISTRY_PORT);
        } catch (RemoteException e) {
            throw new RemoteException("Erro ao conectar ao RMI Registry em " + REGISTRY_HOST + ":" + REGISTRY_PORT, e);
        }
    }
    
    /**
     * Busca um objeto remoto no Registry por nome
     * @param serviceName nome do serviço no Registry
     * @return objeto remoto encontrado
     * @throws RemoteException se houver erro na busca
     */
    public static Object buscarServico(String serviceName) throws RemoteException {
        try {
            Registry registry = locateRegistry();
            return registry.lookup(serviceName);
        } catch (Exception e) {
            throw new RemoteException("Erro ao buscar serviço '" + serviceName + "' no Registry", e);
        }
    }
    
    /**
     * Registra um objeto remoto no Registry
     * @param serviceName nome para registrar o serviço
     * @param remoteObject objeto remoto a registrar
     * @throws RemoteException se houver erro no registro
     */
    public static void registrarServico(String serviceName, Remote remoteObject) throws RemoteException {
        try {
            Registry registry = locateRegistry();
            registry.rebind(serviceName, remoteObject);
        } catch (Exception e) {
            throw new RemoteException("Erro ao registrar serviço '" + serviceName + "' no Registry", e);
        }
    }
    
    /**
     * Remove um objeto remoto do Registry
     * @param serviceName nome do serviço a remover
     * @throws RemoteException se houver erro ao remover
     */
    public static void removerServico(String serviceName) throws RemoteException {
        try {
            Registry registry = locateRegistry();
            registry.unbind(serviceName);
        } catch (Exception e) {
            throw new RemoteException("Erro ao remover serviço '" + serviceName + "' do Registry", e);
        }
    }
    
    /**
     * Lista todos os serviços registrados no Registry
     * @return array com nomes dos serviços
     * @throws RemoteException se houver erro na listagem
     */
    public static String[] listarServicos() throws RemoteException {
        try {
            Registry registry = locateRegistry();
            return registry.list();
        } catch (Exception e) {
            throw new RemoteException("Erro ao listar serviços do Registry", e);
        }
    }
    
    /**
     * Obtém as constantes de configuração
     * @return string com informações de configuração
     */
    public static String obterConfiguracao() {
        return "RMI Registry: " + REGISTRY_HOST + ":" + REGISTRY_PORT;
    }
}
