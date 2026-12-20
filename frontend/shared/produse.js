// Folosit de listele Produse Nerulate și Termen Scurt.
let excelReady;
window.loadExcel = function () {
  if (window.XLSX) return Promise.resolve(window.XLSX);
  if (!excelReady) {
    excelReady = new Promise((resolve, reject) => {
      const script = document.createElement("script");
      script.src = "https://cdnjs.cloudflare.com/ajax/libs/xlsx/0.18.5/xlsx.full.min.js";
      script.onload = () => resolve(window.XLSX);
      script.onerror = () => {
        excelReady = null;
        script.remove();
        reject(new Error("Biblioteca Excel nu s-a putut încărca. Încercați din nou."));
      };
      document.head.appendChild(script);
    });
  }
  return excelReady;
};

window.createProductList = function (container, buildRow) {
  const soldGroup = "Produse vândute";
  const groupName = (item) => item.aria || "Neîncadrat";
  const byName = (a, b) => a.denumire.localeCompare(b.denumire, "ro");
  const totals = new Map();

  function createGroup(name, sold) {
    const group = document.createElement("div");
    group.className = sold ? "arie-group validated-group" : "arie-group";
    group.innerHTML = `
      <button type="button" class="arie-header">
        <span class="arie-nume"></span>
        <span class="arie-count"></span>
        <span class="arie-arrow">▾</span>
      </button>
      <div class="arie-body"></div>
    `;
    group.querySelector(".arie-nume").textContent = name;
    group.querySelector(".arie-count").textContent = totals.get(sold ? soldGroupKey : name);
    group.querySelector("button").onclick = () => group.classList.toggle("collapsed");
    return group;
  }

  const soldGroupKey = Symbol("sold");
  const pagination = window.createPagination(container.closest(".table-scroll"), (page) => {
    const fragment = document.createDocumentFragment();
    const bodies = new Map();
    for (const product of page) {
      const key = product.__validated ? soldGroupKey : groupName(product);
      if (!bodies.has(key)) {
        const group = createGroup(product.__validated ? soldGroup : key, product.__validated);
        fragment.appendChild(group);
        bodies.set(key, group.querySelector(".arie-body"));
      }
      bodies.get(key).appendChild(buildRow(product));
    }
    container.replaceChildren(fragment);
    if (!page.length) {
      container.innerHTML = '<div class="empty-state-nerulate">Nu există produse de afișat.</div>';
    }
  });

  return function showProducts(active, sold, reset, compare = byName) {
    const groups = new Map();
    for (const product of active) {
      const name = groupName(product);
      if (!groups.has(name)) groups.set(name, []);
      groups.get(name).push(product);
    }

    totals.clear();
    const names = [...groups.keys()].sort((a, b) => a.localeCompare(b, "ro"));
    const ordered = names.flatMap((name) => {
      const items = groups.get(name);
      totals.set(name, items.length);
      return items.sort(compare);
    });
    totals.set(soldGroupKey, sold.length);
    pagination.setItems(ordered.concat(sold.sort(byName)), reset);
  };
};
