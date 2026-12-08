(function () {
  document.addEventListener("click", async function (e) {
    var b = e.target.closest(".tog[data-id][data-kind]"); if (!b) return;
    try {
      var r = await fetch("/api/combinations/" + b.dataset.id + "/" + b.dataset.kind, { method: "POST" });
      if (r.status === 401) { location.href = "/login?next=" + encodeURIComponent(location.pathname); return; }
      var d = await r.json();
      document.querySelectorAll('.tog[data-id="' + b.dataset.id + '"][data-kind="' + b.dataset.kind + '"]').forEach(function (x) {
        x.classList.toggle("on", d.on); x.setAttribute("aria-pressed", d.on);
      });
    } catch (err) { alert("Could not save right now. Check your connection and try again."); }
  });
  var f = document.getElementById("filters"); if (!f) return;
  var st = { room: "", style: "" };
  f.querySelectorAll("button.on").forEach(function (b) { st[b.dataset.f] = b.dataset.v; });
  function apply() {
    var n = 0;
    document.querySelectorAll("#grid .card").forEach(function (c) {
      var ok = (!st.room || c.dataset.room === st.room) && (!st.style || c.dataset.style === st.style);
      c.hidden = !ok; if (ok) n++;
    });
    document.getElementById("count").textContent = n + " design" + (n === 1 ? "" : "s");
    document.getElementById("empty").hidden = n > 0;
    var q = new URLSearchParams(); if (st.room) q.set("room", st.room); if (st.style) q.set("style", st.style);
    history.replaceState(null, "", location.pathname + (q.toString() ? "?" + q : ""));
  }
  f.addEventListener("click", function (e) {
    var b = e.target.closest("button"); if (!b) return;
    st[b.dataset.f] = b.dataset.v;
    b.parentNode.querySelectorAll("button").forEach(function (x) { x.classList.toggle("on", x === b); });
    apply();
  });
  apply();
})();
