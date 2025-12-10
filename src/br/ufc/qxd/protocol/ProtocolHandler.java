package br.ufc.qxd.protocol;

import java.rmi.RemoteException;
import java.util.Map;
import java.util.concurrent.atomic.AtomicInteger;
import java.net.InetAddress;

import br.ufc.qxd.util.JsonUtil;
import br.ufc.qxd.util.RemoteObjectRef;
import br.ufc.qxd.remote.RestauranteRemote;
import br.ufc.qxd.remote.DispatcherRemote;

/**
 * ProtocolHandler: implementa um wrapper do protocolo de requisição-resposta
 * com métodos: doOperation, getRequest, sendReply. Uso: cliente chama doOperation
 * que empacota a requisição em JSON, faz lookup do stub e executa o método remoto
 * retornando o resultado serializado em JSON (byte[]).
 */
public class ProtocolHandler {

    private static final AtomicInteger REQUEST_COUNTER = new AtomicInteger(1000);

    public static byte[] doOperation(String serviceName, String methodId, byte[] arguments) throws RemoteException {
        int requestId = REQUEST_COUNTER.getAndIncrement();
        String argsJson = arguments == null ? "{}" : new String(arguments);

        Request req = new Request(0, requestId, serviceName, methodId, argsJson);

        // parse request (server-side emulada)
        Request parsed = getRequest( JsonUtil.toJson(req).getBytes() );

        // lookup service and execute method
        Object service = RemoteObjectRef.buscarServico(serviceName);
        String resultJson = "null";

        if (serviceName.equals("RestauranteService") && service instanceof RestauranteRemote) {
            RestauranteRemote rest = (RestauranteRemote) service;
            Map<String, String> map = JsonUtil.fromJsonToMap(parsed.arguments);
            switch (parsed.methodId) {
                case "obterCardapioBebidas":
                    try {
                        Object[] arr = rest.obterCardapioBebidas();
                        resultJson = JsonUtil.toJson(arr);
                    } catch (Exception e) { resultJson = JsonUtil.errorToJson(e); }
                    break;
                case "obterCardapioSobremesas":
                    try {
                        Object[] arr = rest.obterCardapioSobremesas();
                        resultJson = JsonUtil.toJson(arr);
                    } catch (Exception e) { resultJson = JsonUtil.errorToJson(e); }
                    break;
                case "pedirComida":
                    try {
                        String nomeCliente = map.getOrDefault("nomeCliente", "");
                        String nomePrato = map.getOrDefault("nomePrato", "");
                        double preco = Double.parseDouble(map.getOrDefault("preco", "0"));
                        String observacoes = map.getOrDefault("observacoes", "");
                        Object pedido = rest.pedirComida(nomeCliente, nomePrato, preco, observacoes);
                        resultJson = JsonUtil.toJson(pedido);
                    } catch (Exception e) { resultJson = JsonUtil.errorToJson(e); }
                    break;
                case "pedirBebida":
                    try {
                        String nomeCliente = map.getOrDefault("nomeCliente", "");
                        String nomeBebida = map.getOrDefault("nomeBebida", "");
                        double preco = Double.parseDouble(map.getOrDefault("preco", "0"));
                        int volume = Integer.parseInt(map.getOrDefault("volumeMl", "0"));
                        Object pedido = rest.pedirBebida(nomeCliente, nomeBebida, preco, volume);
                        resultJson = JsonUtil.toJson(pedido);
                    } catch (Exception e) { resultJson = JsonUtil.errorToJson(e); }
                    break;
                case "pedirSobremesa":
                    try {
                        String nomeCliente = map.getOrDefault("nomeCliente", "");
                        String nomeSobremesa = map.getOrDefault("nomeSobremesa", "");
                        double preco = Double.parseDouble(map.getOrDefault("preco", "0"));
                        boolean contemLactose = Boolean.parseBoolean(map.getOrDefault("contemLactose", "false"));
                        Object pedido = rest.pedirSobremesa(nomeCliente, nomeSobremesa, preco, contemLactose);
                        resultJson = JsonUtil.toJson(pedido);
                    } catch (Exception e) { resultJson = JsonUtil.errorToJson(e); }
                    break;
                case "consultarPedido":
                    try {
                        int id = Integer.parseInt(map.getOrDefault("idPedido", "0"));
                        String info = rest.consultarPedido(id);
                        resultJson = JsonUtil.toJson(info);
                    } catch (Exception e) { resultJson = JsonUtil.errorToJson(e); }
                    break;
                default:
                    resultJson = JsonUtil.errorToJson(new IllegalArgumentException("Método não suportado: " + parsed.methodId));
            }
        } else if (serviceName.equals("DispatcherService") && service instanceof DispatcherRemote) {
            DispatcherRemote disp = (DispatcherRemote) service;
            Map<String, String> map = JsonUtil.fromJsonToMap(parsed.arguments);
            try {
                switch (parsed.methodId) {
                    case "rastrearPedido":
                        int id = Integer.parseInt(map.getOrDefault("idPedido", "0"));
                        String rast = disp.rastrearPedido(id);
                        resultJson = JsonUtil.toJson(rast);
                        break;
                    case "obterQuantidadePedidosPendentes":
                        int q = disp.obterQuantidadePedidosPendentes();
                        resultJson = JsonUtil.toJson(q);
                        break;
                    default:
                        resultJson = JsonUtil.errorToJson(new IllegalArgumentException("Método Dispatcher não suportado: " + parsed.methodId));
                }
            } catch (Exception e) { resultJson = JsonUtil.errorToJson(e); }
        } else {
            resultJson = JsonUtil.errorToJson(new IllegalArgumentException("Serviço desconhecido: " + serviceName));
        }

        Reply reply = new Reply(1, requestId, resultJson);
        return JsonUtil.toJson(reply).getBytes();
    }

    public static Request getRequest(byte[] requestBytes) {
        // desserializa Request a partir do JSON
        String json = requestBytes == null ? "{}" : new String(requestBytes);
        Request r = JsonUtil.fromJsonRequest(json);
        return r;
    }

    public static void sendReply(byte[] reply, InetAddress clientHost, int clientPort) {
        // Em implementação RMI pura não usamos sockets para reply; logamos a intenção
        System.out.println("[ProtocolHandler] sendReply (simulado) para " + clientHost + ":" + clientPort);
        System.out.println("[ProtocolHandler] payload: " + new String(reply));
    }
}
