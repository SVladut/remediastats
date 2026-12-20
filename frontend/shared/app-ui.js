(function () {
  const local = ["", "localhost", "127.0.0.1", "[::1]"].includes(location.hostname);
  const API_BASE = local ? "http://localhost:8090/api" : "https://remediastats.onrender.com/api";
  window.remediaApiBase = API_BASE;
  let toastTimer = null;

  // Păstrăm rezultatele filtrate în memorie. Doar pagina curentă ajunge în DOM.
  window.createPagination = function (scrollArea, renderPage) {
    const pageSize = 50;
    let items = [];
    let page = 1;
    const nav = document.createElement("nav");
    nav.className = "list-pagination";
    nav.setAttribute("aria-label", "Paginare");
    nav.hidden = true;
    nav.innerHTML = `
      <span class="page-range"></span>
      <button type="button" aria-label="Prima pagină">«</button>
      <button type="button" aria-label="Pagina anterioară">‹</button>
      <span class="page-number" aria-live="polite"></span>
      <button type="button" aria-label="Pagina următoare">›</button>
      <button type="button" aria-label="Ultima pagină">»</button>
    `;
    scrollArea.after(nav);
    const [first, previous, next, last] = nav.querySelectorAll("button");

    function showPage(target, scrollToTop) {
      const pages = Math.max(1, Math.ceil(items.length / pageSize));
      const newPage = Math.max(1, Math.min(target, pages));
      if (scrollToTop || newPage !== page) scrollArea.scrollTop = 0;
      page = newPage;
      const start = (page - 1) * pageSize;
      const end = Math.min(start + pageSize, items.length);
      nav.hidden = pages === 1;
      nav.querySelector(".page-range").textContent = `${start + 1}–${end} din ${items.length}`;
      nav.querySelector(".page-number").textContent = `Pagina ${page} din ${pages}`;
      first.disabled = previous.disabled = page === 1;
      next.disabled = last.disabled = page === pages;
      renderPage(items.slice(start, end));
    }

    first.onclick = () => showPage(1);
    previous.onclick = () => showPage(page - 1);
    next.onclick = () => showPage(page + 1);
    last.onclick = () => showPage(Math.ceil(items.length / pageSize));

    return {
      setItems(results, reset = false) {
        items = results;
        showPage(reset ? 1 : page, reset);
      },
      clear() {
        items = [];
        nav.hidden = true;
      },
    };
  };

  function showToast(message) {
    let toast = document.getElementById("appToast");
    if (!toast) {
      toast = document.createElement("div");
      toast.id = "appToast";
      toast.className = "app-toast";
      toast.setAttribute("role", "status");
      toast.setAttribute("aria-live", "polite");
      document.body.appendChild(toast);
    }

    toast.textContent = message;
    toast.classList.add("show");
    clearTimeout(toastTimer);
    toastTimer = setTimeout(() => toast.classList.remove("show"), 2600);
  }

  function featureLabel(el) {
    return el?.dataset?.feature || el?.textContent?.trim() || "Functia";
  }

  function setupComingSoon() {
    document.querySelectorAll("[data-coming-soon]").forEach((el) => {
      if (el.id === "btnConfirmaLogout" || el.id === "btnAnuleazaLogout") return;
      if (el.getAttribute("onclick")?.includes("deschideLogout")) return;
      if (el.getAttribute("onclick")?.includes("handleLogout")) return;

      el.classList.add("is-coming-soon");
      el.setAttribute("aria-disabled", "true");
      el.addEventListener("click", (event) => {
        event.preventDefault();
        event.stopPropagation();
        showToast(`${featureLabel(el)} este in curand disponibil.`);
      });
    });
  }

  function setupActiveLinkNoop() {
    document.querySelectorAll("a.menu-item.active, .view-switcher a.view-btn.active").forEach((link) => {
      link.addEventListener("click", (event) => {
        const target = new URL(link.getAttribute("href") || "", window.location.href);
        if (target.pathname === window.location.pathname) {
          event.preventDefault();
        }
      });
    });
  }

  function setupMobileSidebar() {
    const sideMenu = document.getElementById("sideMenu");
    if (!sideMenu) return;

    const applyInitialState = () => {
      if (window.matchMedia("(max-width: 768px)").matches) {
        sideMenu.classList.add("closed");
      }
    };

    applyInitialState();

    document.querySelectorAll(".side-menu a[href]:not([href='#'])").forEach((link) => {
      link.addEventListener("click", () => {
        if (window.matchMedia("(max-width: 768px)").matches) {
          sideMenu.classList.add("closed");
        }
      });
    });
  }

  async function updateTaskMenuCount() {
    const counter = document.getElementById("menuTaskCount");
    if (!counter || document.getElementById("taskTableBody") || !localStorage.getItem("user_id")) return;

    try {
      const res = await fetch(`${API_BASE}/taskuri/summary?finalizat=false`, { priority: "low" });
      if (!res.ok) return;

      const payload = await res.json();
      const summary = payload?.data || payload;
      if (summary && Number.isFinite(Number(summary.total))) {
        counter.textContent = String(summary.total);
      }
    } catch {
      // The page-specific modules still work without the menu count.
    }
  }

  window.showAppToast = showToast;
  window.alert = (message) => showToast(String(message || ""));

  document.addEventListener("DOMContentLoaded", () => {
    setupComingSoon();
    setupActiveLinkNoop();
    setupMobileSidebar();
    updateTaskMenuCount();
  });
})();
