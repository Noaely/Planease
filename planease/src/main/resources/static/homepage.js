// ===== Countdown =====
(function () {
  const el = document.getElementById("countdown");
  if (!el) return;

  // בתבנית Thymeleaf תכניסי hidden input עם תאריך האירוע
  const eventDateStr = el.dataset.date; // לדוג' <div id="countdown" data-date="2025-12-31"></div>
  if (!eventDateStr) return;

  const target = new Date(eventDateStr + "T00:00:00");

  function update() {
    const now = new Date();
    const diff = target - now;
    if (diff <= 0) {
      el.textContent = "Event has started!";
      clearInterval(timer);
      return;
    }
    const days = Math.floor(diff / (1000 * 60 * 60 * 24));
    const hours = Math.floor((diff / (1000 * 60 * 60)) % 24);
    const mins = Math.floor((diff / (1000 * 60)) % 60);
    const secs = Math.floor((diff / 1000) % 60);
    el.textContent = `${days}d ${hours}h ${mins}m ${secs}s`;
  }
  update();
  const timer = setInterval(update, 1000);
})();

// ===== Guests Pie =====
(function () {
  const el = document.getElementById("guestsChart");
  if (!el) return;

  const yes = Number(el.dataset.yes || 0);
  const no = Number(el.dataset.no || 0);
  const none = Number(el.dataset.none || 0);

  if (yes + no + none === 0) {
    el.insertAdjacentHTML("afterend", "<p class='muted'>No guests yet.</p>");
    return;
  }

  new Chart(el, {
    type: "pie",
    data: {
      labels: ["Attending", "Not attending", "No response"],
      datasets: [
        {
          data: [yes, no, none],
          backgroundColor: ["#9db5a3", "#eac7c7", "#c9a968"],
        },
      ],
    },
    options: {
      plugins: { legend: { position: "bottom" } },
    },
  });
})();

// ===== Budget Chart (bar used vs remaining) =====
(function () {
  const el = document.getElementById("budgetChart");
  if (!el) return;

  const total = Number(el.dataset.total || 0);
  const remaining = Number(el.dataset.remaining || 0);
  const used = total - remaining;

  if (total <= 0) {
    el.insertAdjacentHTML("afterend", "<p class='muted'>No budget set.</p>");
    return;
  }

  new Chart(el, {
    type: "bar",
    data: {
      labels: ["Used", "Remaining"],
      datasets: [
        {
          data: [used, remaining],
          backgroundColor: ["#eac7c7", "#9db5a3"],
        },
      ],
    },
    options: {
      plugins: { legend: { display: false } },
      scales: { y: { beginAtZero: true } },
    },
  });
})();

// ===== Video fallback =====
(function () {
  const vid = document.querySelector(".hero__video");
  if (!vid) return;
  vid.addEventListener("error", () => {
    const wrapper = vid.parentElement;
    wrapper.innerHTML =
      '<div class="hero-fallback" style="background:url(/imgs/hero-fallback.jpg) center/cover no-repeat; width:100%; height:100%;"></div>';
  });
})();
