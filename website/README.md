# Farmacia Remedia

Site-ul public are domeniul `farmaciaremedia.ro`. În repository-ul RemediaStats se construiește din `website/`. Aplicația de gestiune folosește `gestiuni.farmaciaremedia.ro` și directoarele `frontend/` și `backend/remediaStats/` de la rădăcina repository-ului.

`frontend/` conține site-ul Astro și panoul de administrare. `backend/` conține serviciul Spring Boot MVC, API-urile și migrațiile Flyway. Spring servește buildul static și randează articolele publicate pe același domeniu. Serviciul folosește Java 25 LTS, Spring Boot 4.2.0, Maven Wrapper, Node.js 24 și MySQL. [Cerințele Spring Boot](https://docs.spring.io/spring-boot/system-requirements.html)

## Construire și pornire

Din directorul `website/`, cu Node.js 24 și JDK 25 în PATH.

```powershell
npm --prefix frontend ci
npm --prefix frontend run build
Set-Location backend
.\mvnw.cmd verify
Set-Location ..
```

Testele Maven folosesc MySQL în Testcontainers și necesită Docker pornit. Pe Linux și macOS, comanda este `./mvnw verify` din `backend/`. Pentru Playwright:

```powershell
npm --prefix frontend exec -- playwright install chromium
node scripts/check.mjs
```

Verificarea pornește un MySQL temporar și un backend cu o parolă aleatorie. Pentru un browser instalat într-un director separat, setează `PLAYWRIGHT_BROWSERS_PATH`.

Generează hashul noii parole într-un terminal interactiv:

```powershell
java -jar backend/target/remedia-web.jar --hash-password
```

Pune rezultatul în `ADMIN_PASSWORD_HASH`. Păstrează valoarea literală a hashului, inclusiv caracterele `$`. În PowerShell, folosește ghilimele simple pentru valoare. Copiază `.env.example` în `.env` dacă fișierul local lipsește. Completează `DB_URL`, `DB_USERNAME`, `DB_PASSWORD` și `ADMIN_PASSWORD_HASH`. Pentru test local HTTP setează `COOKIE_SECURE=false`, `PORT=8080` și `PUBLIC_SITE_URL=http://localhost:8080`.

```powershell
node scripts/run.mjs
```

Site-ul este la [http://localhost:8080/](http://localhost:8080/), panoul la [http://localhost:8080/admin](http://localhost:8080/admin), iar verificarea de stare la [http://localhost:8080/actuator/health](http://localhost:8080/actuator/health). `.env` este ignorat de Git. Backendul citește conexiunea exclusiv din variabilele de mediu. Dacă `ADMIN_PASSWORD_HASH` este gol, site-ul public poate porni, iar autentificarea este indisponibilă.

Pe stația de lucru curentă, portul 8080 este ocupat. Fișierul local folosește portul 8181. Pentru repornirea previzualizării de la [http://127.0.0.1:8181/](http://127.0.0.1:8181/), rulează `node scripts/run.mjs --server.address=127.0.0.1 --spring.profiles.active=local`.

### MySQL local cu Docker Compose

Creează un fișier ignorat de Git numit `.env.docker`, cu `LOCAL_DB_PASSWORD` ales pentru mediul local. Opțional setează `LOCAL_DB_USERNAME` și `LOCAL_DB_PORT`. Utilizatorul implicit este `remedia`, iar portul local implicit este `3317`.

```powershell
docker compose --env-file .env.docker up -d mysql
```

Pentru backendul rulat direct, folosește în `.env` utilizatorul și parola din `.env.docker` și adresa `jdbc:mysql://127.0.0.1:3317/remedia_web?sslMode=DISABLED&connectionTimeZone=UTC&allowPublicKeyRetrieval=true`. Pentru a porni ambele servicii în containere, adaugă hashul în `.env.docker` și rulează `docker compose --env-file .env.docker --profile web up --build -d`. MySQL păstrează datele locale într-un volum. Oprirea obișnuită se face cu `docker compose --env-file .env.docker --profile web down`.

## CloudClusters

1. În **My Applications → Manage → DB & User → Databases**, verifică baza `remedia_web` sau creeaz-o cu `utf8mb4`. Conexiunea locală este deja configurată cu utilizatorul folosit anterior și cu schema `remedia_web`. Pentru un utilizator separat, folosește **DB & User → Users → Create User** și acordă acces Read-Write la `remedia_web` pentru migrații și operațiile aplicației. [Crearea bazelor și utilizatorilor](https://www.cloudclusters.io/docs/general/Creating%20Databases%20and%20Users1605492695.html)
2. În **Overview** preia adresa și portul MySQL. Formatul este `jdbc:mysql://HOST:PORT/remedia_web?sslMode=REQUIRED&connectionTimeZone=UTC`. CloudClusters oferă un certificat CA prin opțiunea SSL. Pentru verificarea identității, adaugă CA în truststore-ul JVM și folosește `sslMode=VERIFY_IDENTITY` dacă hostname-ul corespunde certificatului. [Conectarea MySQL prin SSL](https://www.cloudclusters.io/docs/mysql/Connecting%20to%20MySQL1551249785.html)
3. În Render deschide serviciul, apoi **Connect → Outbound**. În CloudClusters adaugă intervalele CIDR în **Manage → Security → Firewall Rules** și păstrează regulile existente de care depind celelalte aplicații. CloudClusters documentează o limită de cinci IP-uri sau intervale. Dacă lista Render nu încape, folosește IP-uri de ieșire dedicate sau cere CloudClusters extinderea limitei. [IP-uri de ieșire Render](https://render.com/docs/outbound-ip-addresses) · [Firewall CloudClusters](https://www.cloudclusters.io/docs/mysql/Troubleshooting%20Database%20Connection%20Issues1605688567.html)
4. La prima pornire, Flyway creează tabelele în schema conectată. Importul inițial adaugă cele cinci articole și două categorii o singură dată. În admin, **Articole → Importă JSON** acceptă exportul demonstrativ existent, precum și exportul nou cu imaginile incluse. Importul înlocuiește conținutul blogului după confirmare.

## Render

1. Refolosește serviciul Render `remediastats`. Imaginea comună se construiește cu `Dockerfile` din rădăcina repository-ului. [Configurarea serviciului comun](../README.md#serviciul-render)
2. Configurează în Render `DB_URL`, `DB_USERNAME`, `DB_PASSWORD` și `ADMIN_PASSWORD_HASH`. Folosește schema `remedia_web` și salvează datele de conectare în variabilele serviciului Render. Blueprint-ul setează `PUBLIC_SITE_URL=https://www.farmaciaremedia.ro` și cookie-uri Secure. Render furnizează `PORT`.
3. După deploy, verifică `/healthz` pentru starea UP. Deschide `/admin`, publică un articol, apoi verifică adresa lui direct într-o fereastră nouă și în `/sitemap.xml`. Verifică și apariția unui mesaj trimis prin formular în secțiunea Mesaje. [Health checks Render](https://render.com/docs/health-checks)
4. După verificarea serviciului Render, configurează în panoul DNS înregistrările pentru `farmaciaremedia.ro` și `www` conform valorilor afișate în **Custom Domains**. Păstrează înregistrările pentru `gestiuni` și serviciul de e-mail. Verifică în Render domeniul și accesul prin HTTPS. [Domenii personalizate Render](https://render.com/docs/custom-domains)
5. Înainte de schimbări de schemă sau importuri, păstrează un backup al bazei `remedia_web`. Exportă doar schema respectivă din phpMyAdmin sau folosește `mysqldump` dintr-un client MySQL cu TLS. Opțiunea `--result-file` evită schimbarea codării prin redirecționarea PowerShell. Păstrează backupul în afara Git și verifică restaurarea într-o bază de test. [Backup CloudClusters](https://www.cloudclusters.io/docs/runtime/Taking%20a%20System%20Backup1608107795.html)

```powershell
mysqldump --host HOST --port PORT --user UTILIZATOR --password --ssl-mode=REQUIRED --single-transaction --no-tablespaces --set-gtid-purged=OFF --result-file=remedia_web.sql remedia_web
```

## Contract API

Rutele de mai jos au prefixul `/api/v1`. Operațiile care modifică date trimit tokenul din `GET /auth/csrf` în antetul indicat de răspuns. Datele și erorile folosesc JSON, cu excepția uploadului multipart și a fișierelor de imagine.

| Metodă și adresă | Cerere și răspuns |
| --- | --- |
| `GET /auth/csrf` | Returnează `{token, headerName}`. |
| `POST /auth/session` | Primește `{password}`. Răspunde cu `204` și setează sesiunea. Erorile `401` și `429` raportează parola invalidă și blocarea temporară. |
| `GET /auth/session`, `DELETE /auth/session` | Returnează `{authenticated, lockUntil, configured}`, respectiv închide sesiunea cu `204`. |
| `GET /blog/articles?category=`, `GET /blog/articles/{slug}` | Listează articolele publicate sau returnează un articol publicat. |
| `GET /blog/categories` | Returnează categoriile ordonate, fiecare cu `id` și `name`. |
| `GET /admin/content`, `PUT /admin/content` | Citește sau înlocuiește documentul versionat `{version, articles, categories}`. Parametrul `portable=true` include imaginile în export. |
| `POST /admin/articles`, `PUT /admin/articles/{id}`, `DELETE /admin/articles/{id}` | Creează, actualizează sau șterge un articol. Stările sunt `draft` și `published`. |
| `POST /admin/categories`, `PUT /admin/categories/{id}`, `DELETE /admin/categories/{id}`, `PUT /admin/categories/order` | Gestionează categoriile. Ordinea se transmite ca `{ids}`. Ștergerea elimină asocierea cu categoria și păstrează articolele. |
| `POST /admin/images` | Primește câmpul multipart `file` și returnează `{url}`. Acceptă JPG, PNG și WebP de cel mult 5 MB. |
| `POST /analytics/consent`, `POST /analytics/events` | Înregistrează `{accepted}`, respectiv `{type, visitor, pharmacy?}` după acord. Serverul atribuie data evenimentului în fusul Europe/Bucharest. |
| `GET /admin/stats?from=YYYY-MM-DD&to=YYYY-MM-DD` | Returnează `{total, daily, pharmacies}` pentru intervalul inclusiv. Numerele distincte sunt calculate pe întregul interval. |
| `POST /contact` | Primește `{name, email, message}` și confirmă înregistrarea cu `202`. Mesajele sunt disponibile în admin. |
| `GET /admin/messages?page=0`, `DELETE /admin/messages/{id}` | Listează mesajele în ordinea primirii sau șterge un mesaj. |

Un articol are `id`, `slug`, `title`, `body`, `excerpt`, `image`, `alt`, `categoryIds`, `author`, `date` și `status`. Rutele API `/admin/*` cer o sesiune validă, iar erorile folosesc `{code, message, fields?}`. Sesiunea administratorului expiră după 30 de minute de inactivitate. Statisticile numără apăsările pe „Sună”, nu apelurile finalizate.
