#!/usr/bin/env bash
# Roda um experimento de desempenho em condições equivalentes:
#   1. para a API, se estiver rodando na porta 8080
#   2. apaga a pasta data/ (banco H2 em arquivo)
#   3. sobe a API a partir do jar
#   4. roda o k6 com o número de VUs do experimento
#   5. salva o JSON em perf/resultados/ e a saída do terminal em evidencias/perf/
#
# Uso (na raiz do repositório, depois de "mvn -DskipTests package"):
#   ./perf/scripts/rodar-experimento.sh A 10
#   ./perf/scripts/rodar-experimento.sh B 30
set -euo pipefail

EXP="${1:?Informe o experimento (A ou B)}"
VUS="${2:?Informe o número de usuários virtuais}"
K6="${K6:-k6}"

RAIZ="$(cd "$(dirname "$0")/../.." && pwd)"
cd "$RAIZ"

JAR="$(ls target/agendafacil-*.jar 2>/dev/null | grep -v plain | head -1 || true)"
if [ -z "$JAR" ]; then
  echo "Jar não encontrado. Rode antes: mvn -DskipTests package" >&2
  exit 1
fi

# 1. Para a API anterior, se houver
if PID_ANTIGO="$(lsof -ti tcp:8080 2>/dev/null)"; then
  echo "Parando processo na porta 8080 (pid $PID_ANTIGO)"
  kill $PID_ANTIGO || true
  sleep 3
fi

# 2. Banco limpo
rm -rf data/

# 3. Sobe a API
mkdir -p perf/resultados evidencias/perf
java -jar "$JAR" > "perf/resultados/api-experimento-$EXP.log" 2>&1 &
PID_API=$!
trap 'kill $PID_API 2>/dev/null || true' EXIT

echo "Aguardando a API subir (pid $PID_API)..."
for _ in $(seq 1 60); do
  if curl -sf http://localhost:8080/services > /dev/null; then break; fi
  sleep 1
done
curl -sf http://localhost:8080/services > /dev/null || { echo "API não subiu" >&2; exit 1; }
# Pequena pausa para a JVM estabilizar depois do start
sleep 5

# 4 e 5. Executa o experimento
SAIDA="evidencias/perf/experimento-$EXP-saida-k6.txt"
{
  echo "# Experimento $EXP – $VUS VUs, 1 min – $(date '+%Y-%m-%d %H:%M:%S %z')"
  echo "# Máquina: $(nproc) vCPU, $(free -h | awk '/Mem:/ {print $2}') RAM, $(uname -sr)"
  echo "# Java: $(java -version 2>&1 | head -1)"
  echo "# k6: $("$K6" version | head -1)"
  echo
} > "$SAIDA"

"$K6" run --quiet \
  -e VUS="$VUS" \
  --summary-trend-stats "avg,min,med,max,p(90),p(95)" \
  --summary-export "perf/resultados/experimento-$EXP.json" \
  perf/scripts/experimento.js 2>&1 | tee -a "$SAIDA" \
  || echo "Aviso: o k6 terminou com código diferente de 0 (algum threshold foi violado)."

echo
echo "Resultados: perf/resultados/experimento-$EXP.json"
echo "Saída do terminal: $SAIDA"
