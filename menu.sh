#!/bin/bash

# ═════════════════════════════════════════════════════════════════════
# MENU PRINCIPAL - SISTEMA DE DELIVERY RMI
# ═════════════════════════════════════════════════════════════════════
#
# COMO USAR:
#   1. Para INTERAGIR MANUALMENTE com o sistema:
#      - Escolha [1] para iniciar Registry
#      - Escolha [2] para iniciar Servidor
#      - Escolha [3] para iniciar Cliente (você poderá escolher opções)
#
#   2. Para TESTE AUTOMÁTICO (E2E):
#      - Escolha [7] para executar teste completo
#
# ═════════════════════════════════════════════════════════════════════

# Colors for better UX
RED='\033[0;31m'
GREEN='\033[0;32m'
YELLOW='\033[1;33m'
BLUE='\033[0;34m'
CYAN='\033[0;36m'
NC='\033[0m' # No Color

# Paths
SCRIPT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
BIN_DIR="$SCRIPT_DIR/bin"
JAVA_OPTS="-Djava.rmi.server.hostname=127.0.0.1"

# Check if bin directory exists
if [ ! -d "$BIN_DIR" ]; then
    echo -e "${RED}Erro: Diretório 'bin' não encontrado. Execute 'compile.sh' primeiro.${NC}"
    exit 1
fi


# Function to displdfddfdfay main menu
show_menu() {
    echo -e "${CYAN} ╔════════════════════════════════════════════════════════════╗${NC}"
    echo -e "${CYAN} ║     SISTEMA DE DELIVERY RMI - MENU PRINCIPAL               ║${NC}"
    echo -e "${CYAN} ╚════════════════════════════════════════════════════════════╝${NC}"
    echo ""
    echo -e "${GREEN}═══ GERENCIAMENTO DE SERVIÇOS ═══${NC}"
    echo -e "${YELLOW}[1]${NC} Iniciar RMI Registry (porta 1099)"
    echo -e "${YELLOW}[2]${NC} Iniciar Servidor RMI"
    echo -e "${YELLOW}[3]${NC} Iniciar Cliente RMI (${GREEN}use isso para interagir com o sistema${NC})"
    echo -e "${YELLOW}[4]${NC} Desativar RMI Registry e Servidor RMI"
    echo ""
    echo -e "${GREEN}═══ FERRAMENTAS ═══${NC}"
    echo -e "${YELLOW}[5]${NC} Recompilar Projeto"
    echo -e "${YELLOW}[6]${NC} Visualizar Status (processos ativos)"
    echo -e "${YELLOW}[7]${NC} Parar todos os serviços"
    echo ""
    echo -e "${GREEN}═══ TESTES ═══${NC}"
    echo -e "${YELLOW}[8]${NC} ${GREEN}Executar Teste End-to-End AUTOMATIZADO${NC} (Registry + Servidor + Cliente com teste automático)"
    echo -e "${YELLOW}[9]${NC} Limpar logs e arquivos temporários"
    echo ""
    echo -e "${GREEN}═══ SAIR ═══${NC}"
    echo -e "${YELLOW}[10]${NC} Sair do menu"
    echo ""
    echo -e "${BLUE}Escolha uma opção:${NC} "
}

# Function to start RMI Registry
start_registry() {
    echo -e "${GREEN}[*] Iniciando RMI Registry na porta 1099...${NC}"

    # Check if port is already in use
    if lsof -Pi :1099 -sTCP:LISTEN -t >/dev/null 2>&1; then
        echo -e "${YELLOW}[!] Porta 1099 já está em uso. Encerrando processo anterior...${NC}"
        lsof -ti:1099 | xargs kill -9 2>/dev/null || true
        sleep 1
    fi

    cd "$BIN_DIR"
    nohup rmiregistry 1099 > "$SCRIPT_DIR/registry.log" 2>&1 &
    REGISTRY_PID=$!
    echo $REGISTRY_PID > "$SCRIPT_DIR/.registry.pid"
    sleep 2

    if lsof -Pi :1099 -sTCP:LISTEN -t >/dev/null 2>&1; then
        echo -e "${GREEN}RMI Registry iniciado com sucesso (PID: $REGISTRY_PID)${NC}"
        echo -e "${GREEN}Escutando em localhost:1099${NC}"
    else
        echo -e "${RED}Erro ao iniciar RMI Registry${NC}"
        return 1
    fi
    cd - > /dev/null
}

# Function to start server
start_server() {
    echo -e "${GREEN}[*] Iniciando Servidor RMI...${NC}"

    # Verifica se o Registry está ativo
    if ! lsof -Pi :1099 -sTCP:LISTEN -t >/dev/null 2>&1; then
        echo -e "${YELLOW}[!] RMI Registry não está em execução. Iniciando...${NC}"
        start_registry
    fi

    # Inicia o servidor em um novo terminal
    konsole --noclose -e bash -c "cd \"$SCRIPT_DIR\" && java -cp \"$BIN_DIR\" br.ufc.qxd.server.RestauranteServer; exec bash"
}

# Function to start client
start_client() {
    echo -e "${GREEN}[*] Iniciando Cliente RMI em um novo terminal...${NC}"

    # Verifica se o Registry e o Servidor estão ativos
    if ! lsof -Pi :1099 -sTCP:LISTEN -t >/dev/null 2>&1; then
        echo -e "${YELLOW}[!] RMI Registry não está em execução. Iniciando...${NC}"
        start_registry
    fi

    # Abre o cliente em um novo terminal usando konsole
    konsole --noclose -e bash -c "cd \"$SCRIPT_DIR\" && java -cp \"$BIN_DIR\" br.ufc.qxd.client.RestauranteClient"
}

# Function to recompile project
recompile_project() {
    echo -e "${GREEN}[*] Recompilando projeto...${NC}"

    if [ -f "$SCRIPT_DIR/compile.sh" ]; then
        bash "$SCRIPT_DIR/compile.sh"
        if [ $? -eq 0 ]; then
            echo -e "${GREEN}Compilação concluída com sucesso${NC}"
        else
            echo -e "${RED}Erro durante compilação${NC}"
            return 1
        fi
    else
        echo -e "${RED}Script compile.sh não encontrado${NC}"
        return 1
    fi
}

# Function to show status
show_status() {
    echo -e "${CYAN}╔════════════════════════════════════════════════════════════╗${NC}"
    echo -e "${CYAN}║                    STATUS DOS SERVIÇOS                     ║${NC}"
    echo -e "${CYAN}╚════════════════════════════════════════════════════════════╝${NC}"
    echo ""

    # Check RMI Registry
    echo -e "${YELLOW}[RMI Registry]${NC}"
    if lsof -Pi :1099 -sTCP:LISTEN -t >/dev/null 2>&1; then
        REGISTRY_PID=$(lsof -ti:1099)
        echo -e "  ${GREEN}Status: ATIVO${NC}"
        echo -e "  ${GREEN}Porta: 1099${NC}"
        echo -e "  ${GREEN}PID: $REGISTRY_PID${NC}"
    else
        echo -e "  ${RED}Status: INATIVO${NC}"
    fi
    echo ""

    # Check Server
    echo -e "${YELLOW}[Servidor RMI]${NC}"
    if [ -f "$SCRIPT_DIR/.server.pid" ]; then
        SERVER_PID=$(cat "$SCRIPT_DIR/.server.pid" 2>/dev/null)
        if ps -p $SERVER_PID > /dev/null 2>&1; then
            echo -e "  ${GREEN}Status: ATIVO${NC}"
            echo -e "  ${GREEN}PID: $SERVER_PID${NC}"
        else
            echo -e "  ${RED}Status: INATIVO${NC}"
        fi
    else
        echo -e "  ${RED}Status: INATIVO${NC}"
    fi
    echo ""

    # Check logs
    echo -e "${YELLOW}[Logs Disponíveis]${NC}"
    [ -f "$SCRIPT_DIR/registry.log" ] && echo -e "  ${BLUE}→${NC} registry.log"
    [ -f "$SCRIPT_DIR/server.log" ] && echo -e "  ${BLUE}→${NC} server.log"
    echo ""
}

# Function to stop all services
stop_services() {
    echo -e "${YELLOW}[*] Parando todos os serviços...${NC}"

    # Stop server
    if [ -f "$SCRIPT_DIR/.server.pid" ]; then
        SERVER_PID=$(cat "$SCRIPT_DIR/.server.pid" 2>/dev/null)
        if ps -p $SERVER_PID > /dev/null 2>&1; then
            kill -9 $SERVER_PID 2>/dev/null
            echo -e "${GREEN}Servidor parado (PID: $SERVER_PID)${NC}"
        fi
        rm -f "$SCRIPT_DIR/.server.pid"
    fi

    # Stop registry
    if [ -f "$SCRIPT_DIR/.registry.pid" ]; then
        REGISTRY_PID=$(cat "$SCRIPT_DIR/.registry.pid" 2>/dev/null)
        if ps -p $REGISTRY_PID > /dev/null 2>&1; then
            kill -9 $REGISTRY_PID 2>/dev/null
            echo -e "${GREEN}RMI Registry parado (PID: $REGISTRY_PID)${NC}"
        fi
        rm -f "$SCRIPT_DIR/.registry.pid"
    fi

    # Kill any remaining Java processes (careful!)
    pkill -f "rmiregistry" 2>/dev/null || true
    sleep 1
    echo -e "${GREEN}Todos os serviços foram parados${NC}"
}

# Function to run end-to-end test
run_e2e_test() {
    echo -e "${CYAN}╔════════════════════════════════════════════════════════════╗${NC}"
    echo -e "${CYAN}║            TESTE END-TO-END (Registry + Servidor)          ║${NC}"
    echo -e "${CYAN}╚════════════════════════════════════════════════════════════╝${NC}"
    echo ""

    # Stop any running services
    echo -e "${YELLOW}[1/4] Limpando serviços anteriores...${NC}"
    stop_services
    sleep 1

    # Start registry
    echo -e "${YELLOW}[2/4] Iniciando RMI Registry...${NC}"
    start_registry
    if [ $? -ne 0 ]; then
        echo -e "${RED}Teste falhou: Não foi possível inciar Registry${NC}"
        return 1
    fi
    sleep 2

    # Start server
    echo -e "${YELLOW}[3/4] Iniciando Servidor RMI...${NC}"
    start_server
    sleep 2

    # Run client test
    echo -e "${YELLOW}[4/4] Executando Cliente (teste automático)...${NC}"
    echo ""
    cd "$SCRIPT_DIR"
    echo -e "Pedro\n10\n11" | java -cp "$BIN_DIR" br.ufc.qxd.client.RestauranteClient
    TEST_RESULT=$?
    cd - > /dev/null

    echo ""
    echo -e "${CYAN}                 ╔════════════════════════════════════════════════════════════╗${NC}"
    if [ $TEST_RESULT -eq 0 ]; then
        echo -e "${GREEN}            ║                  TESTE CONCLUÍDO COM SUCESSO             ║${NC}"
    else
        echo -e "${RED}              ║                  TESTE FALHOU                           ║${NC}"
    fi
    echo -e "${CYAN}                 ╚════════════════════════════════════════════════════════════╝${NC}"
    echo ""
}

# Function to clean temporary files
clean_temp() {
    echo -e "${YELLOW}[*] Limpando arquivos temporários...${NC}"

    rm -f "$SCRIPT_DIR/registry.log"
    rm -f "$SCRIPT_DIR/server.log"
    rm -f "$SCRIPT_DIR/.registry.pid"
    rm -f "$SCRIPT_DIR/.server.pid"
    rm -f nohup.out

    echo -e "${GREEN}Limpeza concluída${NC}"
}

# Function to handle client menu
client_menu() {
    while true; do
        # clear
        echo -e "${CYAN}╔════════════════════════════════════════════════════════════╗${NC}"
        echo -e "${CYAN}║            MENU DO CLIENTE - SISTEMA RMI                 ║${NC}"
        echo -e "${CYAN}╚════════════════════════════════════════════════════════════╝${NC}"
        echo ""
        echo -e "${GREEN}═══ OPÇÕES DE PEDIDO ═══${NC}"
        echo -e "${YELLOW}[1]${NC} Pedir Comida"
        echo -e "${YELLOW}[2]${NC} Pedir Bebida"
        echo -e "${YELLOW}[3]${NC} Pedir Sobremesa"
        echo -e "${YELLOW}[4]${NC} Voltar ao menu principal"
        echo ""
        echo -e "${BLUE}Escolha uma opção:${NC} "

        read -r client_option

        case $client_option in
            1)
                order_food
                ;;
            2)
                order_drink
                ;;
            3)
                order_dessert
                ;;
            4)
                break
                ;;
            *)
                echo -e "${RED}Opção inválida!${NC}"
                read -p "Pressione Enter para continuar..."
                ;;
        esac
    done
}

# Function to handle food ordering
order_food() {
    echo -e "${CYAN}╔══════════════════════════════════════════════════════════╗${NC}"
    echo -e "${CYAN}║              CARDÁPIO - COMIDAS                          ║${NC}"
    echo -e "${CYAN}╚══════════════════════════════════════════════════════════╝${NC}"
    echo -e "[1] Moqueca de Peixe - R$35,00"
    echo -e "[2] Feijoada Completa - R$38,00"
    echo -e "[3] Bife à Parmegiana - R$42,00"
    echo -e "[4] Lasanha à Bolonhesa - R$28,00"
    echo -e "[5] Peixe Grelhado - R$40,00"
    echo -e "[6] Frango à Parmegiana - R$32,00"
    echo -e "[7] Acarajé - R$12,00"
    echo -e "[8] Pastel de Queijo - R$8,00"
    echo -e "${BLUE}Digite o ID do prato desejado:${NC}"

    read -r food_id

    case $food_id in
        1) food_name="Moqueca de Peixe"; food_price="R$35,00" ;;
        2) food_name="Feijoada Completa"; food_price="R$38,00" ;;
        3) food_name="Bife à Parmegiana"; food_price="R$42,00" ;;
        4) food_name="Lasanha à Bolonhesa"; food_price="R$28,00" ;;
        5) food_name="Peixe Grelhado"; food_price="R$40,00" ;;
        6) food_name="Frango à Parmegiana"; food_price="R$32,00" ;;
        7) food_name="Acarajé"; food_price="R$12,00" ;;
        8) food_name="Pastel de Queijo"; food_price="R$8,00" ;;
        *) echo -e "${RED}ID inválido!${NC}"; return ;;
    esac

    echo -e "Você escolheu: $food_name ($food_price)"
    echo -e "${BLUE}Digite uma observação para o prato (ou pressione Enter para nenhuma):${NC}"
    read -r food_note

    echo -e "${GREEN}Pedido confirmado:${NC} $food_name ($food_price)"
    [ -n "$food_note" ] && echo -e "${GREEN}Observação:${NC} $food_note"
    echo -e "\n${BLUE}Pressione Enter para continuar...${NC}"
    read -r
}

# Function to handle drink ordering
order_drink() {
    echo -e "${CYAN}╔══════════════════════════════════════════════════════════╗${NC}"
    echo -e "${CYAN}║              CARDÁPIO - BEBIDAS                          ║${NC}"
    echo -e "${CYAN}╚══════════════════════════════════════════════════════════╝${NC}"
    echo -e "[1] Suco de Laranja - R$8,00"
    echo -e "[2] Refrigerante - R$6,00"
    echo -e "[3] Água Mineral - R$3,00"
    echo -e "[4] Cerveja - R$10,00"
    echo -e "[5] Vinho Tinto - R$50,00"
    echo -e "[6] Whisky - R$80,00"
    echo -e "[7] Caipirinha - R$15,00"
    echo -e "[8] Água com Gás - R$4,00"
    echo -e "${BLUE}Digite o ID da bebida desejada:${NC}"

    read -r drink_id

    case $drink_id in
        1) drink_name="Suco de Laranja"; drink_price="R$8,00" ;;
        2) drink_name="Refrigerante"; drink_price="R$6,00" ;;
        3) drink_name="Água Mineral"; drink_price="R$3,00" ;;
        4) drink_name="Cerveja"; drink_price="R$10,00" ;;
        5) drink_name="Vinho Tinto"; drink_price="R$50,00" ;;
        6) drink_name="Whisky"; drink_price="R$80,00" ;;
        7) drink_name="Caipirinha"; drink_price="R$15,00" ;;
        8) drink_name="Água com Gás"; drink_price="R$4,00" ;;
        *) echo -e "${RED}ID inválido!${NC}"; return ;;
    esac

    echo -e "Você escolheu: $drink_name ($drink_price)"
    echo -e "${BLUE}Digite uma observação para a bebida (ou pressione Enter para nenhuma):${NC}"
    read -r drink_note

    echo -e "${GREEN}Pedido confirmado:${NC} $drink_name ($drink_price)"
    [ -n "$drink_note" ] && echo -e "${GREEN}Observação:${NC} $drink_note"
    echo -e "\n${BLUE}Pressione Enter para continuar...${NC}"
    read -r
}

# Function to handle dessert ordering
order_dessert() {
    echo -e "${CYAN}╔══════════════════════════════════════════════════════════╗${NC}"
    echo -e "${CYAN}║              CARDÁPIO - SOBREMESAS                       ║${NC}"
    echo -e "${CYAN}╚══════════════════════════════════════════════════════════╝${NC}"
    echo -e "[1] Torta de Limão - R$15,00"
    echo -e "[2] Pudim - R$12,00"
    echo -e "[3] Sorvete - R$10,00"
    echo -e "[4] Mousse de Maracujá - R$18,00"
    echo -e "[5] Bolo de Rolo - R$20,00"
    echo -e "[6] Cocada - R$8,00"
    echo -e "[7] Brigadeiro - R$5,00"
    echo -e "[8] Beijinho - R$5,00"
    echo -e "${BLUE}Digite o ID da sobremesa desejada:${NC}"

    read -r dessert_id

    case $dessert_id in
        1) dessert_name="Torta de Limão"; dessert_price="R$15,00" ;;
        2) dessert_name="Pudim"; dessert_price="R$12,00" ;;
        3) dessert_name="Sorvete"; dessert_price="R$10,00" ;;
        4) dessert_name="Mousse de Maracujá"; dessert_price="R$18,00" ;;
        5) dessert_name="Bolo de Rolo"; dessert_price="R$20,00" ;;
        6) dessert_name="Cocada"; dessert_price="R$8,00" ;;
        7) dessert_name="Brigadeiro"; dessert_price="R$5,00" ;;
        8) dessert_name="Beijinho"; dessert_price="R$5,00" ;;
        *) echo -e "${RED}ID inválido!${NC}"; return ;;
    esac

    echo -e "Você escolheu: $dessert_name ($dessert_price)"
    echo -e "${BLUE}Digite uma observação para a sobremesa (ou pressione Enter para nenhuma):${NC}"
    read -r dessert_note

    echo -e "${GREEN}Pedido confirmado:${NC} $dessert_name ($dessert_price)"
    [ -n "$dessert_note" ] && echo -e "${GREEN}Observação:${NC} $dessert_note"
    echo -e "\n${BLUE}Pressione Enter para continuar...${NC}"
    read -r
}

# Adicionando função para desativar o RMI Registry e o servidor RMI
deactivate_services() {
    echo -e "${YELLOW}[*] Desativando RMI Registry e Servidor RMI...${NC}"

    # Parar o servidor RMI
    if [ -f "$SCRIPT_DIR/.server.pid" ]; then
        SERVER_PID=$(cat "$SCRIPT_DIR/.server.pid" 2>/dev/null)
        if ps -p $SERVER_PID > /dev/null 2>&1; then
            kill -9 $SERVER_PID 2>/dev/null
            echo -e "${GREEN}Servidor RMI desativado (PID: $SERVER_PID)${NC}"
        fi
        rm -f "$SCRIPT_DIR/.server.pid"
    else
        echo -e "${RED}Servidor RMI não está ativo${NC}"
    fi

    # Parar o RMI Registry
    if [ -f "$SCRIPT_DIR/.registry.pid" ]; then
        REGISTRY_PID=$(cat "$SCRIPT_DIR/.registry.pid" 2>/dev/null)
        if ps -p $REGISTRY_PID > /dev/null 2>&1; then
            kill -9 $REGISTRY_PID 2>/dev/null
            echo -e "${GREEN}RMI Registry desativado (PID: $REGISTRY_PID)${NC}"
        fi
        rm -f "$SCRIPT_DIR/.registry.pid"
    else
        echo -e "${RED}RMI Registry não está ativo${NC}"
    fi

    echo -e "${GREEN}Todos os serviços foram desativados${NC}"
}

# Fechando o loop principal
while true; do
    show_menu

    read -r option

    case $option in
        1)
            start_registry
            ;;
        2)
            start_server
            ;;
        3)
            start_client
            ;;
        4)
            deactivate_services
            ;;
        5)
            recompile_project
            ;;
        6)
            show_status
            ;;
        7)
            stop_services
            ;;
        8)
            run_e2e_test
            ;;
        9)
            clean_temp
            ;;
        10)
            echo -e "${GREEN}Saindo do menu...${NC}"
            break
            ;;
        *)
            echo -e "${RED}Opção inválida!${NC}"
            ;;
    esac
done