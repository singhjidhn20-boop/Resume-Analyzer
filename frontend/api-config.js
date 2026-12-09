const queryApi = new URLSearchParams(window.location.search).get("api");
const metaApi = document.querySelector('meta[name="api-base"]')?.content?.trim();
const storedApi = localStorage.getItem("SYNAPSE_API_BASE")?.trim();
const localApi = ["localhost", "127.0.0.1"].includes(window.location.hostname)
  ? "http://localhost:8092"
  : "";
if (queryApi) {
  localStorage.setItem("SYNAPSE_API_BASE", queryApi.replace(/\/$/, ""));
}
const validUrl = (value) => /^https?:\/\//i.test(value || "");
const productionApi = validUrl(queryApi) ? queryApi
  : validUrl(metaApi) ? metaApi
  : validUrl(storedApi) ? storedApi
  : "";
window.SYNAPSE_API_BASE = localApi || productionApi;
