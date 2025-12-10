package br.ufc.qxd.util;

import java.io.Serializable;
import java.util.HashMap;
import java.util.Map;

/**
 * Utilitário para operações com JSON e serialização
 * Pode ser expandido para suportar Gson ou Jackson se necessário
 */
public class JsonUtil {
    
    /**
     * Converte um objeto para uma representação String
     * Implementação básica - pode ser expandida com Gson/Jackson
     * @param obj objeto a converter
     * @return representação do objeto em string
     */
    public static String toJson(Object obj) {
        if (obj == null) {
            return "null";
        }
        
        // Implementação simples de JSON para os tipos utilizados no projeto
        if (obj instanceof String) {
            return "\"" + ((String) obj).replace("\"", "\\\"") + "\"";
        }

        if (obj instanceof Number || obj instanceof Boolean) {
            return obj.toString();
        }

        if (obj instanceof Object[]) {
            Object[] arr = (Object[]) obj;
            StringBuilder sb = new StringBuilder();
            sb.append("[");
            for (int i = 0; i < arr.length; i++) {
                sb.append(toJson(arr[i]));
                if (i < arr.length - 1) sb.append(",");
            }
            sb.append("]");
            return sb.toString();
        }

        if (obj instanceof Map) {
            @SuppressWarnings("unchecked")
            Map<String, Object> map = (Map<String, Object>) obj;
            StringBuilder sb = new StringBuilder();
            sb.append("{");
            int i = 0;
            for (Map.Entry<String, Object> e : map.entrySet()) {
                sb.append("\"").append(e.getKey()).append("\":");
                sb.append(toJson(e.getValue()));
                if (i++ < map.size() - 1) sb.append(",");
            }
            sb.append("}");
            return sb.toString();
        }

        // Fallback: usa toString() entre aspas
        return "\"" + obj.toString().replace("\"", "\\\"") + "\"";
    }
    
    /**
     * Deserializa uma string JSON para um objeto
     * Implementação básica - pode ser expandida com Gson/Jackson
     * @param json string JSON
     * @param classType classe alvo
     * @return objeto deserializado
     */
    public static <T> T fromJson(String json, Class<T> classType) {
        // Implementação básica
        // Pode ser expandida com Gson: new Gson().fromJson(json, classType)
        
        if (json == null || json.isEmpty()) {
            return null;
        }
        
        throw new UnsupportedOperationException(
            "Deserialização JSON genérica não implementada. Use métodos auxiliares específicos."
        );
    }

    public static Map<String, String> fromJsonToMap(String json) {
        Map<String, String> map = new HashMap<>();
        if (json == null) return map;
        json = json.trim();
        if (json.startsWith("{") && json.endsWith("}")) {
            json = json.substring(1, json.length() - 1).trim();
            if (json.isEmpty()) return map;
            // split by commas (naive)
            String[] parts = json.split(",");
            for (String p : parts) {
                String[] kv = p.split(":", 2);
                if (kv.length == 2) {
                    String k = kv[0].trim();
                    String v = kv[1].trim();
                    if (k.startsWith("\"") && k.endsWith("\"")) {
                        k = k.substring(1, k.length() - 1);
                    }
                    if (v.startsWith("\"") && v.endsWith("\"")) {
                        v = v.substring(1, v.length() - 1);
                    }
                    map.put(k, v);
                }
            }
        }
        return map;
    }

    public static String errorToJson(Exception e) {
        String msg = e == null ? "" : e.getMessage();
        return "{\"error\":\"" + msg.replace("\"", "\\\"") + "\"}";
    }

    public static String toJson(br.ufc.qxd.protocol.Request r) {
        if (r == null) return "null";
        StringBuilder sb = new StringBuilder();
        sb.append("{");
        sb.append("\"messageType\":").append(r.messageType).append(",");
        sb.append("\"requestId\":").append(r.requestId).append(",");
        sb.append("\"objectReference\":").append(toJson(r.objectReference)).append(",");
        sb.append("\"methodId\":").append(toJson(r.methodId)).append(",");
        sb.append("\"arguments\":").append(r.arguments == null ? "{}" : r.arguments);
        sb.append("}");
        return sb.toString();
    }

    public static br.ufc.qxd.protocol.Request fromJsonRequest(String json) {
        br.ufc.qxd.protocol.Request r = new br.ufc.qxd.protocol.Request();
        if (json == null) return r;
        json = json.trim();
        if (!json.startsWith("{")) return r;
        // naive parsing
        try {
            Map<String, String> map = fromJsonToMap(json);
            if (map.containsKey("messageType")) r.messageType = Integer.parseInt(map.get("messageType"));
            if (map.containsKey("requestId")) r.requestId = Integer.parseInt(map.get("requestId"));
            if (map.containsKey("objectReference")) r.objectReference = map.get("objectReference");
            if (map.containsKey("methodId")) r.methodId = map.get("methodId");
            if (map.containsKey("arguments")) r.arguments = map.get("arguments");
        } catch (Exception e) {
            // fallback: leave defaults
        }
        return r;
    }

    public static String toJson(br.ufc.qxd.protocol.Reply rep) {
        if (rep == null) return "null";
        StringBuilder sb = new StringBuilder();
        sb.append("{");
        sb.append("\"messageType\":").append(rep.messageType).append(",");
        sb.append("\"requestId\":").append(rep.requestId).append(",");
        sb.append("\"result\":").append(rep.result == null ? "null" : rep.result);
        sb.append("}");
        return sb.toString();
    }
    
    /**
     * Verifica se uma string é um JSON válido
     * @param json string a validar
     * @return true se for JSON válido
     */
    public static boolean isValidJson(String json) {
        if (json == null || json.isEmpty()) {
            return false;
        }
        
        json = json.trim();
        return (json.startsWith("{") && json.endsWith("}")) ||
               (json.startsWith("[") && json.endsWith("]"));
    }
    
    /**
     * Obtém informações sobre um objeto serializable
     * @param obj objeto a inspecionar
     * @return informações do objeto
     */
    public static String inspecionarObjeto(Object obj) {
        if (obj == null) {
            return "null";
        }
        
        StringBuilder sb = new StringBuilder();
        sb.append("Classe: ").append(obj.getClass().getName()).append("\n");
        
        if (obj instanceof Serializable) {
            sb.append("Serializável: Sim\n");
        } else {
            sb.append("Serializável: Não\n");
        }
        
        sb.append("toString(): ").append(obj.toString());
        
        return sb.toString();
    }
    
    /**
     * Cria uma representação formada de um objeto para debug
     * @param obj objeto a formatar
     * @return string formatada
     */
    public static String formatarParaDebug(Object obj) {
        return String.format("[%s] %s", 
            obj != null ? obj.getClass().getSimpleName() : "null",
            obj != null ? obj.toString() : "null"
        );
    }
}
