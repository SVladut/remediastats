(function () {
  const API_BASE = "https://remediastats.onrender.com/api";
  let toastTimer = null;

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
    if (!counter || !localStorage.getItem("user_id")) return;

    try {
      const res = await fetch(`${API_BASE}/taskuri/summary?finalizat=false`);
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
