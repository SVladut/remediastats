import assert from 'node:assert/strict';
import { execFileSync, spawn } from 'node:child_process';
import { randomUUID } from 'node:crypto';
import { once } from 'node:events';
import { existsSync } from 'node:fs';
import { createServer } from 'node:net';
import { join, resolve } from 'node:path';

const java = process.env.JAVA_HOME ? join(process.env.JAVA_HOME,'bin',process.platform === 'win32' ? 'java.exe' : 'java') : 'java';
const jar = resolve(process.env.REMEDIA_JAR || 'backend/target/remedia-web.jar');
assert.ok(existsSync(jar),'Construiește proiectul înainte de test.');
const password = randomUUID();
const hash = execFileSync(java,['-jar',jar,'--hash-password'],{ input:password + '\n',encoding:'utf8' }).trim();
assert.match(hash,/^\$2[aby]\$/);
const container = 'remedia-playwright-' + randomUUID().slice(0,8);
const probe = createServer().listen(0,'127.0.0.1');
await once(probe,'listening');
const port = probe.address().port;
await new Promise(resolve => probe.close(resolve));
const base = 'http://127.0.0.1:' + port;
let backend;
let backendLog = '';
let created = false;

function docker(args, options={}) {
  return execFileSync('docker',args,{ encoding:'utf8', ...options }).trim();
}

async function waitUntil(check,label) {
  for (let attempt=0; attempt<100; attempt++) {
    if (await check()) return;
    await new Promise(resolve => setTimeout(resolve,450));
  }
  throw new Error(label + ' nu a pornit la timp.');
}

try {
  docker(['run','--rm','-d','--name',container,'-p','127.0.0.1::3306',
    '--tmpfs','/var/lib/mysql:rw,size=300m','-e','MYSQL_DATABASE=remedia_web','-e','MYSQL_USER=remedia',
    '-e','MYSQL_PASSWORD','-e','MYSQL_RANDOM_ROOT_PASSWORD=yes','mysql:8.4',
    '--innodb-buffer-pool-size=64M','--performance-schema=OFF'],
    { env:{ ...process.env,MYSQL_PASSWORD:password } });
  created = true;
  const mysqlPort = docker(['port',container,'3306/tcp']).match(/127\.0\.0\.1:(\d+)/)?.[1];
  assert.ok(mysqlPort);
  await waitUntil(() => {
    try {
      return docker(['exec','--env','MYSQL_PWD',container,'mysql','--host=127.0.0.1','--user=remedia',
        '--database=remedia_web','--batch','--skip-column-names','--execute=SELECT 1'],
        { env:{ ...process.env,MYSQL_PWD:password }, stdio:['ignore','pipe','ignore'] }) === '1';
    } catch { return false; }
  },'MySQL');
  console.log('MySQL temporar disponibil.');
  backend = spawn(java,['-jar',jar],{ env:{
    ...process.env, PORT:String(port), COOKIE_SECURE:'false', ADMIN_PASSWORD_HASH:hash,
    PUBLIC_SITE_URL:base, DB_URL:'jdbc:mysql://127.0.0.1:' + mysqlPort + '/remedia_web?sslMode=DISABLED&allowPublicKeyRetrieval=true&connectionTimeZone=UTC',
    DB_USERNAME:'remedia',DB_PASSWORD:password, SEED_ENABLED:'true',
  },stdio:['ignore','pipe','pipe'] });
  for (const stream of [backend.stdout,backend.stderr]) stream.on('data',data => { backendLog = (backendLog + data.toString()).slice(-9000); });
  await waitUntil(async () => {
    if (backend.exitCode !== null) throw new Error('Backendul de test s-a oprit.\n' + backendLog);
    try {
      const response = await fetch(base + '/actuator/health');
      return response.ok && (await response.json()).status === 'UP';
    } catch { return false; }
  },'Backendul');
  console.log('Backend de test disponibil.');
  const tests = spawn(process.execPath,['scripts/verify-frontend.mjs'],{
    cwd:resolve('frontend'),stdio:'inherit',
    env:{ ...process.env,REMEDIA_TEST_BASE:base,REMEDIA_TEST_PASSWORD:password },
  });
  const [exit] = await once(tests,'exit');
  assert.equal(exit,0,'Verificarea Playwright a eșuat.');
} finally {
  if (backend && backend.exitCode === null) {
    backend.kill();
    await once(backend,'exit');
  }
  if (created) {
    try { docker(['stop','-t','5',container]); } catch { /* containerul poate fi deja oprit */ }
  }
}
