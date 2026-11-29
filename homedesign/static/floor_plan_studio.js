(function () {
  var activePlanId = null;

  function setStatus(msg) {
    document.getElementById("fpCloudStatus").textContent = msg;
  }

  document.getElementById("btnApplyPlot").addEventListener("click", function () {
    var len = Number(document.getElementById("fpPlotLen").value) || 40;
    var wid = Number(document.getElementById("fpPlotWid").value) || 30;
    if (window.FloorPlannerBridge) {
      window.FloorPlannerBridge.setPlotBoundary(len, wid);
      setStatus("Plot boundary set to " + wid + "' × " + len + "' (" + (len * wid) + " sq.ft.)");
    }
  });

  document.getElementById("btnSaveCloudPlan").addEventListener("click", async function () {
    if (!window.FloorPlannerBridge) return;
    var name = document.getElementById("fpPlanName").value.trim() || "Custom Floor Plan";
    var len = Number(document.getElementById("fpPlotLen").value) || 40;
    var wid = Number(document.getElementById("fpPlotWid").value) || 30;
    var floors = Number(document.getElementById("fpFloors").value) || 1;
    var payloadObj = window.FloorPlannerBridge.getPayload();
    var rooms = window.FloorPlannerBridge.getRoomSummary();

    var body = {
      planName: name,
      plotLengthFt: len,
      plotWidthFt: wid,
      totalAreaSqFt: len * wid,
      floors: floors,
      planJson: JSON.stringify(payloadObj),
      roomMetadataJson: JSON.stringify(rooms)
    };

    setStatus("Saving...");
    try {
      var url = activePlanId ? "/api/floor-plans/" + activePlanId : "/api/floor-plans";
      var method = activePlanId ? "PUT" : "POST";
      var res = await fetch(url, {
        method: method,
        headers: { "Content-Type": "application/json" },
        body: JSON.stringify(body)
      });
      var json = await res.json();
      if (res.ok && json.data) {
        activePlanId = json.data.id;
        setStatus("Saved! Est. Budget: ₹" + Number(json.data.estimatedBudgetInr || 0).toLocaleString("en-IN"));
        var sel = document.getElementById("fpSavedSelect");
        if (!sel.querySelector('option[value="' + activePlanId + '"]')) {
          var opt = document.createElement("option");
          opt.value = activePlanId;
          opt.textContent = json.data.planName + " (" + wid + "x" + len + " ft)";
          sel.appendChild(opt);
        }
        sel.value = activePlanId;
      } else {
        setStatus("Save failed: " + (json.message || "Error"));
      }
    } catch (err) {
      setStatus("Could not reach backend.");
    }
  });

  document.getElementById("btnLoadCloudPlan").addEventListener("click", async function () {
    var sel = document.getElementById("fpSavedSelect");
    var id = sel.value;
    if (!id) {
      setStatus("Select a saved plan first.");
      return;
    }
    try {
      var res = await fetch("/api/floor-plans/" + id);
      var json = await res.json();
      if (res.ok && json.data) {
        var plan = json.data;
        activePlanId = plan.id;
        document.getElementById("fpPlanName").value = plan.planName || "";
        if (plan.plotLengthFt) document.getElementById("fpPlotLen").value = plan.plotLengthFt;
        if (plan.plotWidthFt) document.getElementById("fpPlotWid").value = plan.plotWidthFt;
        if (plan.floors) document.getElementById("fpFloors").value = plan.floors;
        window.FloorPlannerBridge.loadPayload(JSON.parse(plan.planJson));
        setStatus("Loaded '" + plan.planName + "'");
      }
    } catch (err) {
      setStatus("Could not load plan.");
    }
  });

  document.getElementById("btnDeleteCloudPlan").addEventListener("click", async function () {
    var sel = document.getElementById("fpSavedSelect");
    var id = sel.value;
    if (!id || !confirm("Delete this saved floor plan?")) return;
    var res = await fetch("/api/floor-plans/" + id, { method: "DELETE" });
    if (res.ok) {
      var opt = sel.querySelector('option[value="' + id + '"]');
      if (opt) opt.remove();
      if (String(activePlanId) === String(id)) activePlanId = null;
      setStatus("Floor plan deleted.");
    }
  });

  document.getElementById("btnMatchBlueprints").addEventListener("click", async function () {
    var box = document.getElementById("fpIntegrationResults");
    box.hidden = false;
    box.innerHTML = "<p class='meta'>Finding matching blueprints...</p>";
    var len = Number(document.getElementById("fpPlotLen").value) || 40;
    var wid = Number(document.getElementById("fpPlotWid").value) || 30;
    var floors = Number(document.getElementById("fpFloors").value) || 1;
    var rooms = window.FloorPlannerBridge ? window.FloorPlannerBridge.getRoomSummary() : [];
    var bedrooms = Math.max(1, rooms.filter(function (r) { return /bed/i.test(r.label); }).length || 2);

    try {
      var res = await fetch("/api/floor-plans/match-blueprints", {
        method: "POST",
        headers: { "Content-Type": "application/json" },
        body: JSON.stringify({
          plotLengthFt: len,
          plotWidthFt: wid,
          floors: floors,
          bedrooms: bedrooms,
          bathrooms: Math.max(1, bedrooms),
          budget: 5000000
        })
      });
      var json = await res.json();
      var list = json.data || [];
      if (!list.length) {
        box.innerHTML = "<p class='meta'>No matching blueprints found for these dimensions.</p>";
        return;
      }
      box.innerHTML = "<strong>Matching Blueprints from Catalog:</strong><div class='saved-list'>" +
        list.slice(0, 3).map(function (item) {
          var bp = item.blueprint;
          return "<div class='saved-item'><div><strong>" + bp.blueprintName + "</strong> (" + item.matchScore + "% match)<br><small class='meta'>" +
            bp.plotDimensions + " · " + bp.bedrooms + "BHK · " + bp.floors + " floor(s) · Est. ₹" +
            Number(bp.estimatedCost).toLocaleString("en-IN") + "</small></div></div>";
        }).join("") + "</div>";
    } catch (err) {
      box.innerHTML = "<p class='meta'>Could not load blueprint matches.</p>";
    }
  });

  document.getElementById("btnEstimatePlanBudget").addEventListener("click", async function () {
    var box = document.getElementById("fpIntegrationResults");
    box.hidden = false;
    box.innerHTML = "<p class='meta'>Calculating construction budget...</p>";
    var len = Number(document.getElementById("fpPlotLen").value) || 40;
    var wid = Number(document.getElementById("fpPlotWid").value) || 30;
    var floors = Number(document.getElementById("fpFloors").value) || 1;
    var rooms = window.FloorPlannerBridge ? window.FloorPlannerBridge.getRoomSummary() : [];
    var roomArea = rooms.reduce(function (acc, r) { return acc + (r.areaSqFt || 0); }, 0);
    var builtUp = roomArea > 100 ? roomArea * floors : (len * wid * floors * 0.75);

    try {
      var res = await fetch("/api/ai/estimate-budget", {
        method: "POST",
        headers: { "Content-Type": "application/json" },
        body: JSON.stringify({
          builtUpAreaSqFt: builtUp,
          floors: floors,
          finishQuality: "STANDARD"
        })
      });
      var json = await res.json();
      var d = json.data || {};
      var br = d.costBreakdownInr || {};
      box.innerHTML = "<strong>Construction Budget Estimate (" + Math.round(builtUp) + " sq.ft.): ₹" +
        Number(d.estimatedTotalCostInr || 0).toLocaleString("en-IN") + "</strong>" +
        "<p class='meta'>Structure: ₹" + Number(br.foundationAndStructure || 0).toLocaleString("en-IN") +
        " · Masonry: ₹" + Number(br.brickworkAndPlastering || 0).toLocaleString("en-IN") +
        " · Flooring: ₹" + Number(br.flooringAndTiles || 0).toLocaleString("en-IN") +
        " · Electrical/Plumbing: ₹" + Number(br.electricalAndPlumbing || 0).toLocaleString("en-IN") + "</p>";
    } catch (err) {
      box.innerHTML = "<p class='meta'>Could not calculate budget.</p>";
    }
  });
})();
