#!/bin/bash

# Script para iniciar o RMI Registry
# Uso: bash start-registry.sh

cd bin

echo "Iniciando RMI Registry na porta 1099..."
echo "Para interromper, pressione Ctrl+C"
echo ""

rmiregistry 1099

