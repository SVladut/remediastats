/* === LOGICA PAGINA LOGIN === */
let pwVisible = false;

function togglePw() {
    pwVisible = !pwVisible;
    const passInput = document.getElementById('password');
    const eyeIcon = document.getElementById('eyeIcon');
    
    passInput.type = pwVisible ? 'text' : 'password';
    eyeIcon.innerHTML = pwVisible
        ? '<path d="M17.94 17.94A10.07 10.07 0 0112 20c-7 0-11-8-11-8a18.45 18.45 0 015.06-5.94M9.9 4.24A9.12 9.12 0 0112 4c7 0 11 8 11 8a18.5 18.5 0 01-2.16 3.19m-6.72-1.07a3 3 0 11-4.24-4.24"/><line x1="1" y1="1" x2="23" y2="23"/>'
        : '<path d="M1 12s4-8 11-8 11 8 11 8-4 8-11 8-11-8-11-8z"/><circle cx="12" cy="12" r="3"/>';
}

function showError(msg) {
    const el = document.getElementById('errorMsg');
    const textEl = document.getElementById('errorText');
    if (textEl) textEl.textContent = msg;
    if (el) {
        el.classList.remove('show');
        void el.offsetWidth; // Trigger reflow pentru animație
        el.classList.add('show');
    }
}

async function handleLogin() {
    const user = document.getElementById('username').value.trim();
    const pass = document.getElementById('password').value;
    const btn = document.getElementById('btnLogin');

    document.getElementById('errorMsg')?.classList.remove('show');

    if (!user) { showError('Introdu numele de utilizator.'); return; }
    if (!pass) { showError('Introdu parola.'); return; }

    btn.classList.add('loading');
    btn.disabled = true;

    try {
        const response = await fetch('https://remediastats.onrender.com/api/auth/login', {
            method: 'POST',
            headers: { 'Content-Type': 'application/json' },
            body: JSON.stringify({ username: user, password: pass })
        });

        const data = await response.json();

        if (response.ok) {
            // Salvare date în browser
            localStorage.setItem('user_id', data.id);
            localStorage.setItem('user_name', data.username);
            localStorage.setItem('user_rol', data.role); // Serverul returnează 'role'

            btn.querySelector('.btn-text').textContent = 'Autentificat!';
            
            setTimeout(() => {
                window.location.href = '../necesar/comenzi_normale.html';
            }, 500);
        } else {
            showError(data.message || 'Utilizator sau parolă incorectă.');
        }
    } catch (error) {
        console.error('Eroare autentificare:', error);
        showError('Nu s-a putut contacta serverul.');
    } finally {
        btn.classList.remove('loading');
        btn.disabled = false;
    }
}

// Navigare prin tastatură
document.getElementById('username')?.addEventListener('keydown', (e) => {
    if (e.key === 'Enter') document.getElementById('password').focus();
});

document.getElementById('password')?.addEventListener('keydown', (e) => {
    if (e.key === 'Enter') handleLogin();
});

function showForgot(e) {
    e.preventDefault();
    alert('Contactați administratorul de sistem pentru resetarea parolei.');
}
