/**
 * LOGOUT.JS — Gestionare Deconectare
 *
 * Cum se folosește:
 *   1. Adaugă <link rel="stylesheet" href="logout.css"> în <head>
 *   2. Adaugă conținutul din logout.html înainte de </body>
 *   3. Adaugă <script src="logout.js"></script> înainte de </body>
 *   4. Pe butonul de Deconectare din sidebar adaugă: onclick="deschideLogout()"
 */

(function () {

  const overlay  = document.getElementById('popupLogout');
  const btnAnu   = document.getElementById('btnAnuleazaLogout');
  const btnConf  = document.getElementById('btnConfirmaLogout');

  // Deschide popup
  window.deschideLogout = function () {
    if (overlay) overlay.classList.add('activ');
  };

  // Închide popup
  function inchideLogout() {
    if (overlay) overlay.classList.remove('activ');
  }

  // Anulează
  btnAnu?.addEventListener('click', inchideLogout);

  // Click pe fundal = închide
  overlay?.addEventListener('click', (e) => {
    if (e.target === overlay) inchideLogout();
  });

  // Escape = închide
  document.addEventListener('keydown', (e) => {
    if (e.key === 'Escape') inchideLogout();
  });

  // Confirmare deconectare
  btnConf?.addEventListener('click', () => {
    btnConf.classList.add('loading');
    btnConf.textContent = 'Se deconectează...';

    // Șterge toate datele din localStorage
    localStorage.removeItem('user_id');
    localStorage.removeItem('user_name');
    localStorage.removeItem('user_rol');
    localStorage.removeItem('user_gestiune');

    // Redirecționează la login după o scurtă pauză (feedback vizual)
    setTimeout(() => {
      window.location.href = '../login/login.html';
    }, 400);
  });

})();
