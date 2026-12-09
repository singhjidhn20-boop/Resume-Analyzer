(async () => {
  const apiBase = (window.SYNAPSE_API_BASE || "").replace(/\/$/, "");
  const apiUrl = (path) => apiBase ? apiBase + path : path;
  async function readJson(response) {
    const text = await response.text();
    try {
      return JSON.parse(text);
    } catch {
      throw new Error(`API returned ${response.status}: ${text.slice(0, 80) || "non-JSON response"}`);
    }
  }
  const status = document.querySelector("#databaseStatus");
  if (status) {
    try {
      const response = await fetch(apiUrl("/api/health"));
      const data = await readJson(response);
      status.textContent = data.database === "postgresql"
        ? "PostgreSQL connected"
        : "Demo database ready";
    } catch {
      status.textContent = "Backend unavailable";
    }
  }

  document.querySelectorAll(".text-button").forEach((button) => {
    button.addEventListener("click", () => {
      const input = button.parentElement.querySelector("input");
      input.type = input.type === "password" ? "text" : "password";
      button.textContent = input.type === "password" ? "Show" : "Hide";
    });
  });

  document.querySelectorAll(".login-form").forEach((form) => {
    form.addEventListener("submit", async (event) => {
      event.preventDefault();
      const button = form.querySelector("button[type=submit]");
      const error = form.querySelector(".form-error");
      button.disabled = true;
      error.textContent = "";
      try {
        const response = await fetch(apiUrl("/api/auth/demo"), {
          method: "POST",
          headers: { "Content-Type": "application/json" },
          body: JSON.stringify(Object.fromEntries(new FormData(form)))
        });
        const data = await readJson(response);
        if (!response.ok) throw new Error(data.error || "Authentication failed");
        localStorage.setItem("synapse_demo_token", data.token);
        localStorage.setItem("synapse_demo_user", JSON.stringify(data.user));
        window.location.href = form.dataset.target;
      } catch (exception) {
        error.textContent = exception.message;
      } finally {
        button.disabled = false;
      }
    });
  });
})();
