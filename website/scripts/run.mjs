import { spawn } from 'node:child_process';
import { existsSync } from 'node:fs';
import { join } from 'node:path';

if (existsSync('.env')) process.loadEnvFile('.env');
const executable = process.env.JAVA_HOME ? join(process.env.JAVA_HOME,'bin',process.platform === 'win32' ? 'java.exe' : 'java') : 'java';
const jar = process.env.REMEDIA_JAR || 'backend/target/remedia-web.jar';
if (!existsSync(jar)) throw new Error('Construiește backendul înainte de pornire.');
const env = { ...process.env };
for (const key of ['PORT','PUBLIC_SITE_URL','COOKIE_SECURE']) if (env[key] === '') delete env[key];
const child = spawn(executable,['-jar',jar,...process.argv.slice(2)],{ stdio:'inherit',env });
child.once('error',error => { console.error(error.message); process.exitCode = 1; });
child.once('exit',code => { process.exitCode = code ?? 1; });
process.once('SIGINT',() => child.kill());
process.once('SIGTERM',() => child.kill());
