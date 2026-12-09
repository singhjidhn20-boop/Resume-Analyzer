window.SYNAPSE_API_BASE =
  window.SYNAPSE_API_BASE ||
  document.querySelector('meta[name="api-base"]')?.content ||
  localStorage.getItem("SYNAPSE_API_BASE") ||
  "";
