// Desafio 3 – Teste de Desempenho do AgendaFácil (k6)
//
// Endpoint testado: GET /appointments (RF03)
// Massa de dados: setup() cria 50 agendamentos em horários distintos em 2030.
//
// O mesmo script é usado nos dois experimentos; muda só o número de usuários:
//   Experimento A: k6 run -e VUS=10 ...
//   Experimento B: k6 run -e VUS=30 ...
// Veja o comando completo em docs/desempenho.md.

import http from 'k6/http';
import { check, fail } from 'k6';

const BASE_URL = __ENV.BASE_URL || 'http://localhost:8080';
const VUS = parseInt(__ENV.VUS || '10', 10);
const DURATION = __ENV.DURATION || '1m';
const TOTAL_AGENDAMENTOS = 50;

export const options = {
  vus: VUS,
  duration: DURATION,
  // Critérios de referência (não interrompem o teste, só marcam ✓/✗ no resumo)
  thresholds: {
    http_req_failed: ['rate<0.01'],
    http_req_duration: ['p(95)<500'],
  },
};

const JSON_HEADERS = { headers: { 'Content-Type': 'application/json' } };

function pad(n) {
  return String(n).padStart(2, '0');
}

// 50 horários distintos: 10 por dia (08h às 17h), de 02/01/2030 a 06/01/2030.
// O serviço 1 dura 30 min, então nenhum horário se sobrepõe (RN04).
function horario(i) {
  const dia = 2 + Math.floor(i / 10);
  const hora = 8 + (i % 10);
  return `2030-01-${pad(dia)}T${pad(hora)}:00:00`;
}

export function setup() {
  // Confere se a API está no ar antes de começar
  const ping = http.get(`${BASE_URL}/services`);
  if (ping.status !== 200) {
    fail(`API indisponível em ${BASE_URL} (status ${ping.status})`);
  }

  let criados = 0;
  for (let i = 0; i < TOTAL_AGENDAMENTOS; i++) {
    const body = JSON.stringify({
      clientName: `Cliente Perf ${i + 1}`,
      clientContact: `3199${String(i).padStart(7, '0')}`,
      serviceId: 1,
      startTime: horario(i),
    });
    const res = http.post(`${BASE_URL}/appointments`, body, JSON_HEADERS);
    if (res.status === 201) {
      criados++;
    } else {
      fail(`Falha ao criar agendamento ${i + 1}: status ${res.status} ${res.body}. ` +
           'Apague a pasta data/ e reinicie a API antes do experimento.');
    }
  }
  console.log(`setup: ${criados} agendamentos criados`);
  return { criados };
}

export default function (data) {
  const res = http.get(`${BASE_URL}/appointments`);
  check(res, {
    'status 200': (r) => r.status === 200,
    'lista com os 50 agendamentos': (r) => {
      try {
        return r.json().length === data.criados;
      } catch (e) {
        return false;
      }
    },
  });
}
