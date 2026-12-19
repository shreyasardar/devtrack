
import http from 'k6/http';
import { check, sleep, fail } from 'k6';

const BASE = __ENV.BASE_URL || 'http://devtrack-backend-service:8080';
const VUS = Number(__ENV.VUS || 50);
const PROJECT_ID = 1;

export const options = {
  stages: [
    { duration: '20s', target: VUS },
    { duration: '60s', target: VUS },
    { duration: '10s', target: 0 },
  ],
  thresholds: {
    http_req_failed: ['rate<0.01'],
    http_req_duration: ['p(95)<500'],
  },
};

function headers(token) {
  return {
    headers: {
      'Content-Type': 'application/json',
      Authorization: `Bearer ${token}`,
    },
  };
}

export function setup() {
  const login = http.post(
    `${BASE}/api/auth/login`,
    JSON.stringify({
      email: __ENV.BENCH_EMAIL,
password: __ENV.BENCH_PASSWORD,
    }),
    { headers: { 'Content-Type': 'application/json' } }
  );

  if (!check(login, {
    'login succeeded': r => r.status === 200,
  })) {
    fail(`Login failed: ${login.status} ${login.body}`);
  }

  const token = login.json('token');

  if (!token) fail('JWT missing');

  return { token, projectId: PROJECT_ID };
}

export default function (data) {
  const params = headers(data.token);
  const random = Math.random();
  let response;

  if (random < 0.7) {
    response = http.get(
      `${BASE}/api/projects/${data.projectId}/issues?priority=HIGH&page=0&size=10`,
      params
    );
  } else if (random < 0.9) {
    response = http.get(
      `${BASE}/api/projects/${data.projectId}/issues?search=login&page=0&size=10`,
      params
    );
  } else {
    response = http.post(
      `${BASE}/api/projects/${data.projectId}/issues`,
      JSON.stringify({
        title: `VU issue ${__VU}-${__ITER}`,
        description: 'Benchmark load issue',
        priority: 'LOW',
      }),
      params
    );
  }

  check(response, {
    'request succeeded': r => r.status === 200 || r.status === 201,
  });

  sleep(0.2);
}
