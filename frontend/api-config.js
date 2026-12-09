const queryApi = new URLSearchParams(window.location.search).get("api");
const metaApi = document.querySelector('meta[name="api-base"]')?.content?.trim();
const storedApi = localStorage.getItem("SYNAPSE_API_BASE")?.trim();
if (queryApi) {
  localStorage.setItem("SYNAPSE_API_BASE", queryApi.replace(/\/$/, ""));
}
window.SYNAPSE_API_BASE =
  window.SYNAPSE_API_BASE ||
  queryApi ||
  metaApi ||
  storedApi ||
  "";
