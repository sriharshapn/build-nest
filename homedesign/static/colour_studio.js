(function () {
  var DEFAULT_PALETTE = {
    walls: "#D9D4CC",
    ceiling: "#F4F2EE",
    flooring: "#B9A58C",
    doors: "#8A6A4A",
    woodwork: "#8A6A4A",
    furniture: "#2F6F6A",
    accent: "#C19A4B"
  };

  var PART_LABELS = {
    walls: "Walls",
    ceiling: "Ceiling",
    flooring: "Flooring",
    doors: "Doors",
    woodwork: "Woodwork",
    furniture: "Furniture",
    accent: "Accent wall"
  };

  var state = Object.assign({}, DEFAULT_PALETTE);
  var activePart = "walls";
  var activeCategory = "";
  var editingPaletteId = null;

  function updatePreview() {
    document.getElementById("svgWalls").setAttribute("fill", state.walls);
    document.getElementById("svgCeiling").setAttribute("fill", state.ceiling);
    document.getElementById("svgFlooring").setAttribute("points", "0,196 400,196 400,260 0,260");
    document.getElementById("svgFlooring").setAttribute("fill", state.flooring);
    document.getElementById("svgDoors").setAttribute("fill", state.doors);
    document.getElementById("svgWoodwork").setAttribute("fill", state.woodwork);
    document.getElementById("svgWoodTrim").setAttribute("fill", state.woodwork);
    document.getElementById("svgWindowWood").setAttribute("stroke", state.woodwork);
    document.getElementById("svgWindowMullion").setAttribute("stroke", state.woodwork);
    document.getElementById("svgFurniture").setAttribute("fill", state.furniture);
    document.getElementById("svgFurnitureBack").setAttribute("fill", state.furniture);
    document.getElementById("svgAccentWall").setAttribute("fill", state.accent);
    document.getElementById("svgAccentTrim").setAttribute("fill", state.accent);
    document.getElementById("svgAccentLamp").setAttribute("fill", state.accent);
    document.getElementById("svgAccentCushion").setAttribute("fill", state.accent);

    document.querySelectorAll("#partTabs .part-tab").forEach(function (btn) {
      var part = btn.dataset.part;
      btn.querySelector("i").style.background = state[part];
      btn.classList.toggle("on", part === activePart);
    });

    document.getElementById("activePartLabel").textContent = PART_LABELS[activePart];
    document.getElementById("activePartHex").textContent = state[activePart];
  }

  async function loadHarmonies(hex) {
    document.getElementById("harmonyBaseHex").textContent = hex;
    var container = document.getElementById("harmonyResults");
    container.innerHTML = "<p class='meta'>Loading harmonies...</p>";
    try {
      var res = await fetch("/api/colours/harmonies?hex=" + encodeURIComponent(hex));
      var json = await res.json();
      var data = json.data || {};
      var groups = [
        { key: "complementary", label: "Complementary" },
        { key: "monochromatic", label: "Monochromatic" },
        { key: "analogous", label: "Analogous" },
        { key: "triadic", label: "Triadic" }
      ];
      container.innerHTML = "";
      groups.forEach(function (g) {
        var row = document.createElement("div");
        row.className = "harmony-row";
        var title = document.createElement("strong");
        title.textContent = g.label + ": ";
        title.style.minWidth = "125px";
        row.appendChild(title);

        (data[g.key] || []).forEach(function (item) {
          var c = item.colour;
          var hexVal = c ? c.hexCode : item.computedHex;
          var name = c ? c.colourName : hexVal;
          var chip = document.createElement("button");
          chip.type = "button";
          chip.className = "harmony-chip";
          chip.innerHTML = "<i style='background:" + hexVal + "'></i><span>" + name + " (" + hexVal + ")</span>";
          chip.addEventListener("click", function () {
            state[activePart] = hexVal;
            updatePreview();
          });
          row.appendChild(chip);
        });
        container.appendChild(row);
      });
    } catch (e) {
      container.innerHTML = "<p class='meta'>Could not load harmonies.</p>";
    }
  }

  function filterSwatches() {
    var q = document.getElementById("colourSearch").value.trim().toLowerCase();
    var visible = 0;
    document.querySelectorAll("#swatchGrid .swatch-card").forEach(function (card) {
      var matchCat = !activeCategory || card.dataset.cat === activeCategory;
      var matchQuery = !q || card.dataset.name.toLowerCase().includes(q) || card.dataset.hex.toLowerCase().includes(q);
      var show = matchCat && matchQuery;
      card.hidden = !show;
      if (show) visible++;
    });
    document.getElementById("colourCount").textContent = visible + " colour" + (visible === 1 ? "" : "s");
  }

  document.getElementById("partTabs").addEventListener("click", function (e) {
    var btn = e.target.closest(".part-tab");
    if (!btn) return;
    activePart = btn.dataset.part;
    updatePreview();
    loadHarmonies(state[activePart]);
  });

  document.getElementById("colourCategories").addEventListener("click", function (e) {
    var btn = e.target.closest("button");
    if (!btn) return;
    activeCategory = btn.dataset.cat;
    this.querySelectorAll("button").forEach(function (b) { b.classList.toggle("on", b === btn); });
    filterSwatches();
  });

  document.getElementById("colourSearch").addEventListener("input", filterSwatches);

  document.getElementById("swatchGrid").addEventListener("click", function (e) {
    var card = e.target.closest(".swatch-card");
    if (!card) return;
    applyColourToActivePart(card.dataset.hex, true);
  });

  function applyColourToActivePart(hex, refreshHarmonies) {
    var clean = String(hex || "").trim().toUpperCase();
    if (!clean.startsWith("#")) clean = "#" + clean;
    if (!/^#[0-9A-F]{6}$/.test(clean)) return;
    state[activePart] = clean;
    document.getElementById("customColorPicker").value = clean;
    document.getElementById("customHexInput").value = clean;
    updatePreview();
    if (refreshHarmonies) {
      loadHarmonies(clean);
    }
  }

  var colorPicker = document.getElementById("customColorPicker");
  var hexInput = document.getElementById("customHexInput");

  colorPicker.addEventListener("input", function () {
    applyColourToActivePart(this.value, false);
  });

  colorPicker.addEventListener("change", function () {
    applyColourToActivePart(this.value, true);
  });

  hexInput.addEventListener("input", function () {
    var val = this.value.trim();
    if (!val.startsWith("#")) val = "#" + val;
    if (/^#[0-9A-Fa-f]{6}$/.test(val)) {
      applyColourToActivePart(val, false);
    }
  });

  document.getElementById("btnApplyCustomHex").addEventListener("click", function () {
    applyColourToActivePart(hexInput.value, true);
  });

  document.getElementById("btnResetPalette").addEventListener("click", function () {
    state = Object.assign({}, DEFAULT_PALETTE);
    editingPaletteId = null;
    document.getElementById("paletteNameInput").value = "";
    updatePreview();
    loadHarmonies(state[activePart]);
  });

  document.getElementById("btnSavePalette").addEventListener("click", async function () {
    var nameInput = document.getElementById("paletteNameInput");
    var name = nameInput.value.trim() || ("Custom " + document.getElementById("recRoom").value + " Palette");
    var payload = {
      paletteName: name,
      roomType: document.getElementById("recRoom").value,
      interiorStyle: document.getElementById("recStyle").value,
      budget: Number(document.getElementById("recBudget").value) || 200000,
      wallsHex: state.walls,
      ceilingHex: state.ceiling,
      flooringHex: state.flooring,
      doorsHex: state.doors,
      woodworkHex: state.woodwork,
      furnitureHex: state.furniture,
      accentHex: state.accent
    };
    try {
      var url = editingPaletteId ? "/api/palettes/" + editingPaletteId : "/api/palettes";
      var method = editingPaletteId ? "PUT" : "POST";
      var res = await fetch(url, {
        method: method,
        headers: { "Content-Type": "application/json" },
        body: JSON.stringify(payload)
      });
      if (res.ok) {
        location.reload();
      } else {
        alert("Could not save palette. Check backend connection.");
      }
    } catch (err) {
      alert("Could not save palette right now.");
    }
  });

  document.getElementById("savedPalettesList").addEventListener("click", async function (e) {
    var loadBtn = e.target.closest(".load-pal");
    if (loadBtn) {
      state.walls = loadBtn.dataset.walls;
      state.ceiling = loadBtn.dataset.ceiling;
      state.flooring = loadBtn.dataset.flooring;
      state.doors = loadBtn.dataset.doors;
      state.woodwork = loadBtn.dataset.woodwork;
      state.furniture = loadBtn.dataset.furniture;
      state.accent = loadBtn.dataset.accent;
      editingPaletteId = loadBtn.dataset.id;
      document.getElementById("paletteNameInput").value = loadBtn.dataset.name;
      updatePreview();
      loadHarmonies(state[activePart]);
      return;
    }
    var delBtn = e.target.closest(".del-pal");
    if (delBtn) {
      var id = delBtn.dataset.id;
      var res = await fetch("/api/palettes/" + id, { method: "DELETE" });
      if (res.ok) {
        delBtn.closest(".saved-item").remove();
      }
    }
  });

  document.getElementById("btnRecommendPalettes").addEventListener("click", async function () {
    var container = document.getElementById("recommendedPalettes");
    container.innerHTML = "<span class='meta'>Finding palettes...</span>";
    var payload = {
      roomType: document.getElementById("recRoom").value,
      style: document.getElementById("recStyle").value,
      budget: document.getElementById("recBudget").value
    };
    try {
      var res = await fetch("/api/colours/recommend-palette", {
        method: "POST",
        headers: { "Content-Type": "application/json" },
        body: JSON.stringify(payload)
      });
      var json = await res.json();
      var list = json.data || [];
      container.innerHTML = "";
      list.forEach(function (item) {
        var c = item.colours;
        var chip = document.createElement("button");
        chip.type = "button";
        chip.className = "harmony-chip";
        chip.innerHTML = "<i style='background:" + c.walls + "'></i><i style='background:" + c.accent + "'></i><span>" + item.paletteName + " (" + item.budgetRange + ")</span>";
        chip.addEventListener("click", function () {
          state = Object.assign({}, c);
          updatePreview();
          loadHarmonies(state[activePart]);
        });
        container.appendChild(chip);
      });
    } catch (err) {
      container.innerHTML = "<span class='meta'>Could not load recommendations.</span>";
    }
  });

  document.getElementById("btnDesignSuggestions").addEventListener("click", async function () {
    var box = document.getElementById("designSuggestionsBox");
    var content = document.getElementById("designSuggestionsContent");
    box.hidden = false;
    content.innerHTML = "<p class='meta'>Analyzing your selected palette...</p>";
    try {
      var res = await fetch("/api/colours/design-suggestions", {
        method: "POST",
        headers: { "Content-Type": "application/json" },
        body: JSON.stringify({
          roomType: document.getElementById("recRoom").value,
          style: document.getElementById("recStyle").value,
          budget: document.getElementById("recBudget").value,
          wallsHex: state.walls,
          flooringHex: state.flooring,
          woodworkHex: state.woodwork
        })
      });
      var json = await res.json();
      var designs = (json.data && json.data.recommendedDesigns) || [];
      if (!designs.length) {
        content.innerHTML = "<p class='meta'>No matching designs found.</p>";
        return;
      }
      var top = designs[0].design;
      content.innerHTML =
        "<dl class='elements'>" +
        "<dt>Matched Style</dt><dd>" + top.designName + " (" + top.budgetRangeLabel + ")</dd>" +
        "<dt>Furniture</dt><dd>" + top.furnitureRecommendations + "</dd>" +
        "<dt>Woodwork</dt><dd>" + top.woodworkDesign + "</dd>" +
        "<dt>Flooring</dt><dd>" + top.flooringColour + " " + top.flooringType.toLowerCase() + "</dd>" +
        "<dt>Lighting</dt><dd>" + top.lightingSuggestions + "</dd>" +
        "<dt>Décor</dt><dd>" + top.decorSuggestions + "</dd>" +
        "</dl>";
    } catch (err) {
      content.innerHTML = "<p class='meta'>Could not load design suggestions.</p>";
    }
  });

  updatePreview();
  loadHarmonies(state[activePart]);
})();
