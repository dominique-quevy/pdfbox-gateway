Petit smoke test multipart qui poste sample.pdf sur l’endpoint /api/v1/upload/extract/text.
import http from 'k6/http';
import { check, sleep } from 'k6';
import { FormData } from 'https://jslib.k6.io/formdata/0.0.2/index.js';

export const options = { vus: 1, duration: '10s' };

const pdf = open('./sample.pdf', 'b');

export default function () {
  const fd = new FormData();
  fd.append('file', http.file(pdf, 'sample.pdf', 'application/pdf'));
  const res = http.post('http://localhost:8080/api/v1/upload/extract/text',
                        fd.body(),
                        { headers: { 'Content-Type': `multipart/form-data; boundary=${fd.boundary}` } });
  check(res, { 'status 200': (r) => r.status === 200 });
  sleep(1);
}
