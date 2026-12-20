window.createOrderTable = function ({
  tableBody, buildRow, filterAndSort, updatePermissions, updateCount,
}) {
  const columns = tableBody.closest("table").tHead.rows[0].cells.length;
  let orders = [];
  let request = null;

  function message(text) {
    const row = document.createElement("tr");
    const cell = row.insertCell();
    cell.colSpan = columns;
    cell.style.textAlign = "center";
    cell.textContent = text;
    tableBody.replaceChildren(row);
  }

  const pagination = window.createPagination(tableBody.closest(".content"), (page) => {
    if (page.length) {
      tableBody.replaceChildren(...page.map(buildRow));
    } else {
      message(orders.length ? "Nu există înregistrări pentru filtrele selectate." : "Nu există înregistrări.");
    }
    updatePermissions();
  });

  function render(reset = false) {
    if (request) return;
    const results = filterAndSort(orders);
    updateCount?.(results);
    pagination.setItems(results, reset);
  }

  async function load(url, reset = true) {
    request?.abort();
    const controller = new AbortController();
    request = controller;
    orders = [];
    pagination.clear();
    message("Se încarcă comenzile...");
    updatePermissions();
    updateCount?.([]);
    try {
      const response = await fetch(url, { signal: controller.signal, priority: "high" });
      if (!response.ok) throw new Error(`HTTP ${response.status}`);
      const payload = await response.json();
      if (controller.signal.aborted) return;
      const data = Array.isArray(payload) ? payload : payload?.data ?? payload?.content ?? payload?.items;
      if (!Array.isArray(data)) throw new Error("Format de răspuns invalid.");
      orders = data.slice().reverse();
      request = null;
      render(reset);
    } catch (error) {
      if (controller.signal.aborted) return;
      request = null;
      console.error("Eroare la încărcarea comenzilor:", error);
      message("Eroare la încărcarea comenzilor.");
    }
  }

  function upsert(item) {
    const index = orders.findIndex((order) => String(order.id) === String(item.id));
    if (index < 0) orders.unshift(item);
    else orders[index] = { ...orders[index], ...item };
    render();
  }

  function remove(id) {
    const index = orders.findIndex((order) => String(order.id) === String(id));
    if (index >= 0) orders.splice(index, 1);
    render();
  }

  return {
    get items() { return orders; },
    load,
    upsert,
    remove,
    refreshResults: () => render(true),
  };
};
