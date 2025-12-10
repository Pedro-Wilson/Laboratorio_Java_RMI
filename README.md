# Sistema de Delivery RMI - Trabalho 2

Sistema distribuído de delivery de comida utilizando **RMI (Remote Method Invocation)** com **protocolo de requisição-resposta** e **representação externa em JSON**.

**Disciplina:** Sistemas Distribuídos  
**Semestre:** 2025.2  
**Universidade:** Universidade Federal do Ceará (UFC)

---

## Conformidade com Requisitos

### 1. Protocolo de Requisição-Resposta
- ✅ **doOperation()** - Implementado em `ProtocolHandler.java`
- ✅ **getRequest()** - Desempacota requisição JSON
- ✅ **sendReply()** - Encapsula resposta JSON
- ✅ **Sem sockets** - Uso exclusivo de RMI

### 2. Representação Externa
- ✅ **JSON** - Implementado em `JsonUtil.java`
- ✅ Serialização de argumentos e resultados
- ✅ Pass-by-value através de JSON

### 3. Entidades e Relacionamentos
| Requisito | Mínimo | Implementado | Status |
|-----------|--------|--------------|--------|
| Classes de entidades | 4 | 7 | ✅ |
| Agregação ("tem-um") | 2 | 3+ | ✅ |
| Extensão ("é-um") | 2 | 4 | ✅ |
| Métodos remotos | 4 | **18** | ✅ |

### 4. Métodos Remotos por Interface
- **RestauranteRemote**: 7 métodos
- **DispatcherRemote**: 5 métodos
- **AvaliadorRemote**: 6 métodos (novo)

### 5. Passagem de Dados
- ✅ **Pass-by-Reference**: Interfaces Remote
- ✅ **Pass-by-Value**: Serializable + JSON

---

## Estrutura do Projeto

```
trabalho2/
├── src/br/ufc/qxd/
│   ├── client/                 # Cliente RMI
│   │   ├── ProtocoloRMI.java
│   │   └── RestauranteClient.java
│   ├── entities/               # Entidades (7 classes)
│   │   ├── Pedido.java
│   │   ├── PedidoComida.java
│   │   ├── PedidoBebida.java
│   │   ├── PedidoSobremesa.java
│   │   ├── Bebida.java
│   │   ├── Sobremesa.java
│   │   └── Avaliavel.java
│   ├── protocol/               # Protocolo requisição-resposta (NOVO)
│   │   ├── Request.java
│   │   ├── Reply.java
│   │   └── ProtocolHandler.java
│   ├── remote/                 # Interfaces Remote (3 interfaces)
│   │   ├── RestauranteRemote.java
│   │   ├── DispatcherRemote.java
│   │   └── AvaliadorRemote.java
│   ├── server/                 # Implementações servidor
│   │   ├── RestauranteImpl.java
│   │   ├── DispatcherImpl.java
│   │   ├── AvaliadorImpl.java (NOVO)
│   │   └── RestauranteServer.java
│   └── util/                   # Utilitários
│       ├── JsonUtil.java (atualizado)
│       └── RemoteObjectRef.java
├── bin/                        # Classes compiladas (21 .class)
├── compile.sh                  # Script de compilação
├── menu.sh                     # Menu interativo (NOVO)
└── README.md                   # Documentação
```

---

## Arquitetura Distribuída

### Entidades (7 classes) - br.ufc.qxd.entities/
| Classe | Tipo | Descrição |
|--------|------|-----------|
| `Pedido.java` | Classe base | Agregadora principal com coleções |
| `PedidoComida.java` | Estende Pedido | Pedido de comida específico |
| `PedidoBebida.java` | Estende Pedido | Pedido de bebida específico |
| `PedidoSobremesa.java` | Estende Pedido | Pedido de sobremesa específico |
| `Bebida.java` | Entidade | Item de bebida individual |
| `Sobremesa.java` | Entidade | Item de sobremesa individual |
| `Avaliavel.java` | Interface | Contrato para avaliações |

### Interfaces Remotas (3 interfaces) - br.ufc.qxd.remote/
| Interface | Métodos | Status |
|-----------|---------|--------|
| `RestauranteRemote` | 7 métodos | ✅ Implementada |
| `DispatcherRemote` | 5 métodos | ✅ Implementada |
| `AvaliadorRemote` | 6 métodos | ✅ Novo (Trabalho 2) |

**Métodos Remotos:**
```java
RestauranteRemote:
  - obterCardapioBebidas()
  - obterCardapioSobremesas()
  - pedirComida(String, int, String)
  - pedirBebida(String, int)
  - pedirSobremesa(String, int)
  - consultarPedido(int)
  - obterDetalhePedido(int)

DispatcherRemote:
  - despacharPedido(int)
  - rastrearPedido(int)
  - registrarEntrega(int)
  - obterDetalhesRastreamento(int)
  - obterQuantidadePedidosPendentes()

AvaliadorRemote:
  - avaliarPedido(int, int, String)
  - obterAvaliacao(int)
  - obterMediaAvaliacoes()
  - obterQuantidadeAvaliacoes()
  - obterMelhorComentario()
  - pedidoJaAvaliado(int)
```

### Protocolo de Requisição-Resposta (NOVO) - br.ufc.qxd.protocol/
| Classe | Descrição |
|--------|-----------|
| `Request.java` | Envelope Serializable para requisições |
| `Reply.java` | Envelope Serializable para respostas |
| `ProtocolHandler.java` | Implementa doOperation/getRequest/sendReply |

**Estrutura das Mensagens:**
```java
// Request
{
  "messageType": 0,
  "requestId": 1000,
  "objectReference": "RestauranteService",
  "methodId": "obterCardapioBebidas",
  "arguments": "{}"
}

// Reply
{
  "messageType": 1,
  "requestId": 1000,
  "result": "[array de resultados]"
}
```

### Servidor (3 implementações) - br.ufc.qxd.server/
| Classe | Implementa | Status |
|--------|-----------|--------|
| `RestauranteImpl.java` | RestauranteRemote | ✅ |
| `DispatcherImpl.java` | DispatcherRemote | ✅ |
| `AvaliadorImpl.java` | AvaliadorRemote | ✅ Novo |
| `RestauranteServer.java` | Main Server RMI | ✅ |

### Cliente (2 classes) - br.ufc.qxd.client/
| Classe | Descrição |
|--------|-----------|
| `RestauranteClient.java` | Cliente RMI com menu interativo (10 opções) |
| `ProtocoloRMI.java` | Interface de protocolo |

### Utilitários - br.ufc.qxd.util/
| Classe | Descrição |
|--------|-----------|
| `JsonUtil.java` | Serialização JSON para requisições/respostas |
| `RemoteObjectRef.java` | Referência de objeto remoto com lookup |

---

## Como Compilar

```bash
# Método 1: Script automático
bash compile.sh

# Método 2: Comando javac
javac -d bin src/br/ufc/qxd/client/*.java \
             src/br/ufc/qxd/entities/*.java \
             src/br/ufc/qxd/protocol/*.java \
             src/br/ufc/qxd/remote/*.java \
             src/br/ufc/qxd/server/*.java \
             src/br/ufc/qxd/util/*.java
```

**Resultado esperado:**
```
✓ Compilação concluída com sucesso!
✓ 21 arquivos .class gerados em: bin/
```

---

## Como Executar

### Opção 1: Menu Interativo (Recomendado)
```bash
./menu.sh
```

**Opções disponíveis:**
```
[1] Iniciar RMI Registry (porta 1099)
[2] Iniciar Servidor RMI
[3] Iniciar Cliente RMI
[4] Recompilar Projeto
[5] Visualizar Status (processos ativos)
[6] Parar todos os serviços
[7] Executar Teste End-to-End (Registry + Servidor + Cliente)
[8] Limpar logs e arquivos temporários
[9] Sair
```

**Teste rápido:**
```bash
./menu.sh
# Escolher opção [7]
```

### Opção 2: Manual (Passo a Passo)

#### Terminal 1: RMI Registry
```bash
cd bin
rmiregistry 1099
```

#### Terminal 2: Servidor
```bash
java -Djava.rmi.server.hostname=127.0.0.1 -cp bin br.ufc.qxd.server.RestauranteServer
```

#### Terminal 3: Cliente
```bash
java -cp bin br.ufc.qxd.client.RestauranteClient
```

---

## Teste End-to-End

Teste automático que valida toda a cadeia (Registry → Servidor → Cliente → Protocolo):

```bash
./menu.sh
# Escolher opção [7]
```

**Resultado esperado:**
```
✓ RMI Registry iniciado (PID: XXXX)
✓ Servidor registrado com 3 serviços
✓ Cliente conectado com sucesso
✓ doOperation executado
✓ JSON de resposta retornado
✓ Menu funcional
✓ Cliente finalizado com sucesso
```

---

## Teste de Protocolo

Dentro do cliente, selecione **opção 10** (Testar doOperation):

```
[*] Executando doOperation para obterCardapioBebidas...
Resposta (JSON): {
  "messageType":1,
  "requestId":1000,
  "result":[
    "Refrigerante Cola - Refrigerante gelado sabor cola (R$5,00 / 350ml)",
    "Suco Natural Laranja - Suco natural de laranja fresco (R$7,50 / 300ml)",
    "Água com Gás - Água mineral com gás (R$3,00 / 400ml)",
    "Chá Gelado - Chá gelado sabor limão (R$4,00 / 300ml)",
    "Café Espresso - Café expresso quente (R$3,50 / 100ml)"
  ]
}
```

---

## Implementação do Protocolo Requisição-Resposta

### Fluxo de Comunicação

```
CLIENT                                    SERVER
  |                                         |
  |--- doOperation(svc, mtd, args) ------->|
  |                                         |
  |                                    getRequest()
  |                                    select object
  |                                    execute method
  |                                         |
  |<---- sendReply(resultJSON) ------------|
  |                                         |
```

### Classes Principais

#### Request.java
```java
public class Request implements Serializable {
    int messageType;        // 0 = Request
    int requestId;          // ID único
    String objectReference; // Nome do serviço
    String methodId;        // Nome do método
    String arguments;       // JSON com argumentos
}
```

#### Reply.java
```java
public class Reply implements Serializable {
    int messageType;     // 1 = Reply
    int requestId;       // ID da requisição original
    String result;       // JSON com resultado
}
```

#### ProtocolHandler.java
```java
// Implementa os 3 métodos do protocolo
public static byte[] doOperation(String serviceName, String methodId, byte[] arguments)
public static Request getRequest(byte[] requestData)
public static void sendReply(byte[] reply, InetAddress clientHost, int clientPort)
```

### JsonUtil.java - Representação Externa

```java
// Principais funções
public static String toJson(Object obj)
public static Map<String, String> fromJsonToMap(String json)
public static String errorToJson(Exception e)
public static String toJson(Request req)
public static String toJson(Reply reply)
```

---

## Configuração RMI

### Variáveis de Ambiente
```bash
# Evita issue com 127.0.1.1
-Djava.rmi.server.hostname=127.0.0.1

# Classpath
-cp bin
```

### Registry
- **Porta**: 1099 (padrão RMI)
- **Host**: localhost (127.0.0.1)
- **Serviços Registrados**:
  - `RestauranteService` → `RestauranteImpl`
  - `DispatcherService` → `DispatcherImpl`
  - `AvaliadorService` → `AvaliadorImpl`

---

## Conceitos RMI Utilizados

- ✅ **Remote Interface** - Interface que define métodos remotos
- ✅ **Serialization** - Objetos transmitidos entre cliente e servidor
- ✅ **Registry** - Registro de objetos remotos em localhost:1099
- ✅ **Stub/Skeleton** - Proxy automático gerado pelo RMI
- ✅ **Remote Exception** - Tratamento de exceções em chamadas remotas
- ✅ **Pass-by-Value** - Entidades com Serializable + JSON
- ✅ **Pass-by-Reference** - Interfaces Remote retornam stubs

---

## Checklist de Conformidade

| Requisito | Esperado | Implementado | ✅ |
|-----------|----------|--------------|-----|
| Protocolo doOperation/getRequest/sendReply | Sim | Sim | ✅ |
| Representação externa (Protobuf/JSON/XML) | Sim | JSON | ✅ |
| Classes de entidades | 4+ | 7 | ✅ |
| Agregação ("tem-um") | 2+ | 3+ | ✅ |
| Extensão ("é-um") | 2+ | 4 | ✅ |
| Métodos para invocação remota | 4+ | 18 | ✅ |
| Pass-by-reference | Sim | Remote interfaces | ✅ |
| Pass-by-value | Sim | Serializable + JSON | ✅ |
| Compilação sem erros | Sim | 21 .class | ✅ |
| Teste funcional | Sim | E2E ok | ✅ |

---

## Troubleshooting

### Erro: "Port 1099 already in use"
```bash
# Encontrar processo
lsof -i :1099

# Matar processo
kill -9 <PID>

# Ou usar menu.sh:
./menu.sh -> opção [6] (Parar serviços)
```

### Erro: "ClassNotFoundException"
```bash
# Problema: Registry não iniciado em bin/
# Solução: Usar menu.sh opção [1] ou [7]

# Ou manualmente:
cd bin && rmiregistry 1099 &
```

### Erro: "Connection refused"
```bash
# Verificar status
./menu.sh -> opção [5] (Status)

# Reiniciar server
./menu.sh -> opção [2] (Iniciar Servidor)
```

---

## Arquivos Principais

| Arquivo | Tipo | Linhas | Descrição |
|---------|------|--------|-----------|
| `ProtocolHandler.java` | Novo | ~130 | Handler do protocolo |
| `Request.java` | Novo | ~30 | Envelope de requisição |
| `Reply.java` | Novo | ~25 | Envelope de resposta |
| `JsonUtil.java` | Atualizado | ~80 | Serialização JSON |
| `AvaliadorImpl.java` | Novo | ~100 | Serviço avaliador |
| `RestauranteServer.java` | Atualizado | ~120 | Servidor RMI |
| `RestauranteClient.java` | Atualizado | ~300 | Cliente interativo |
| `menu.sh` | Novo | ~350 | Menu shell |

**Total de arquivos Java**: 21

---

## Referências

- [Java RMI Documentation](https://docs.oracle.com/javase/tutorial/rmi/)
- [Remote Object Serialization](https://docs.oracle.com/javase/8/docs/technotes/guides/rmi/spec.html)
- [Protocol Buffers](https://developers.google.com/protocol-buffers)

---

## Destaques da Implementação

### Protocolo Explícito
- ✅ Requisição/resposta modeladas como Serializable
- ✅ JSON como representação externa
- ✅ doOperation/getRequest/sendReply conforme especificação

### Arquitetura Limpa
- ✅ Separação cliente/servidor/protocolo/entidades
- ✅ Interfaces Remote bem definidas
- ✅ Implementações coesas

### Gerenciamento de Processos
- ✅ Menu shell com cores ANSI
- ✅ Detecção de ports em uso
- ✅ Limpeza automática de PIDs

### Teste Automatizado
- ✅ E2E valida registry → servidor → cliente → protocolo
- ✅ Entrada de dados automática (sem interação)
- ✅ Resultado JSON verificável

---

## Status da Entrega

- ✅ Código-fonte compilado e funcional
- ✅ Todos os requisitos atendidos
- ✅ Testes E2E passando
- ✅ Menu interativo operacional
- ✅ Documentação completa
- ✅ Pronto para submissão MOODLE

---

**Sistema de Delivery RMI - Implementação Completa com Protocolo Requisição-Resposta e JSON!**

