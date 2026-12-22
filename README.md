# RemediaStats și Farmacia Remedia

Serviciul Docker de la rădăcina repository-ului servește ambele domenii printr-un singur port Render.

| Adresă | Aplicație | Conexiune MySQL |
| --- | --- | --- |
| `gestiuni.farmaciaremedia.ro` | RemediaStats și API-ul `/api/` | `STATS_DB_URL`, `STATS_DB_USERNAME`, `STATS_DB_PASSWORD` |
| `farmaciaremedia.ro` | Site public, `/admin` și API-ul `/api/v1/` | `DB_URL`, `DB_USERNAME`, `DB_PASSWORD` pentru schema `remedia_web` |

NGINX selectează aplicația după domeniu. Procesele Java ascultă pe interfața internă a containerului. Domeniul `remediastats.onrender.com` servește interfața de gestiune. Ruta `/healthz` verifică conexiunea ambelor aplicații la bazele lor de date.

Site-ul public poate fi verificat la [previzualizarea de pe Render](https://remediastats.onrender.com/website-preview/) înainte de configurarea DNS. Previzualizarea afișează paginile și articolele publicate. Formularul de contact este dezactivat, iar vizitele sunt excluse din statistici.

[Panoul de administrare de pe Render](https://remediastats.onrender.com/admin) folosește parola site-ului configurată prin `ADMIN_PASSWORD_HASH`. Modificările din panou se salvează în baza de date a site-ului, `remedia_web`.

## Serviciul Render

Modifică serviciul **remediastats** existent. În **Settings** folosește repository-ul RemediaStats, lasă **Root Directory** gol, setează Dockerfile-ul la `./Dockerfile`, contextul Docker la `.` și **Health Check Path** la `/healthz`. Dacă serviciul este deja gestionat prin Blueprint, actualizează definiția aceluiași serviciu conform `render.yaml`. Păstrează planul și regiunea existente. [Servicii web](https://render.com/docs/web-services) · [Actualizarea unui serviciu prin Blueprint](https://render.com/docs/infrastructure-as-code#adding-an-existing-resource)

Setează conexiunile MySQL și `ADMIN_PASSWORD_HASH` în **Environment**. Expunerea în Git a unei parole necesită rotirea ei și actualizarea tuturor serviciilor care o folosesc. Pentru RemediaStats setează schema existentă în `STATS_DB_URL`. Containerul rulează aplicația de gestiune cu inițializarea SQL dezactivată, astfel încât lansarea să folosească schema existentă. Site-ul public folosește Flyway pentru `remedia_web`. [Rotirea secretelor în GitHub](https://docs.github.com/en/authentication/keeping-your-account-and-data-secure/removing-sensitive-data-from-a-repository)

Configurarea Java folosește implicit 76 MB heap pentru site și 96 MB pentru RemediaStats. Poți seta `WEBSITE_JAVA_HEAP` și `STATS_JAVA_HEAP` în **Environment**. Pentru planul Starter, verifică în container limita de 512 MB și 0,5 CPU cu ambele aplicații pornite și nomenclatorul încărcat. Heapul reprezintă o parte din memoria totală a instanței.

Înainte de mutarea traficului, verifică `/healthz`, autentificarea RemediaStats și site-ul pe Render. Adaugă ambele domenii în **Custom Domains** și folosește valorile Render în panoul DNS. Pentru domeniul principal păstrează o copie a înregistrărilor curente pentru revenire. Păstrează înregistrările MX și TXT pentru e-mail. [Configurarea domeniilor pe Render](https://render.com/docs/custom-domains)

Instrucțiunile pentru lucrul separat la site sunt în [website/README.md](website/README.md).
