#!/bin/bash

# Script de compilação para o projeto RMI
# Uso: bash compile.sh

echo "==================================================="
echo "Compilando projeto RMI - Trabalho 2"
echo "==================================================="
echo ""

# Cores para output
GREEN='\033[0;32m'
RED='\033[0;31m'
YELLOW='\033[1;33m'
NC='\033[0m' # No Color

# Verifica se o diretório bin existe
if [ ! -d "bin" ]; then
    echo -e "${YELLOW}[*] Criando diretório bin...${NC}"
    mkdir -p bin
fi

# Limpa arquivos .class antigos
echo -e "${YELLOW}[*] Limpando compilações anteriores...${NC}"
find bin -name "*.class" -delete
echo -e "${GREEN}✓ Limpeza concluída${NC}"
echo ""

# Compila os arquivos Java
echo -e "${YELLOW}[*] Compilando arquivos Java...${NC}"
javac -d bin -encoding UTF-8 src/br/ufc/qxd/**/*.java 2>&1

# Verifica se a compilação foi bem-sucedida
if [ $? -eq 0 ]; then
    echo -e "${GREEN}✓ Compilação concluída com sucesso!${NC}"
    echo ""
    echo -e "${GREEN}Arquivos .class gerados em: bin/${NC}"
    echo ""
    
    # Lista os arquivos compilados
    echo "Arquivos compilados:"
    find bin -name "*.class" -type f | sort | sed 's|bin/||' | sed 's|\.class||' | sed 's|/|.|g' | sed 's/^/  ✓ /'
    
else
    echo -e "${RED}✗ Erro na compilação!${NC}"
    exit 1
fi

echo ""
echo "==================================================="
echo "Para executar:"
echo "  1. RMI Registry: cd bin && rmiregistry 1099"
echo "  2. Servidor: java -cp bin br.ufc.qxd.server.RestauranteServer"
echo "  3. Cliente: java -cp bin br.ufc.qxd.client.RestauranteClient"
echo "==================================================="
