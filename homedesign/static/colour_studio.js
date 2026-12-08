(function () {
  var DEFAULT_PALETTE = {
    walls: "#D9D4CC",
    ceiling: "#F4F2EE",
    flooring: "#B9A58C",
    doors: "#1F1F1F",
    woodwork: "#8A6A4A",
    furniture: "#2F6F6A",
    accent: "#D9D4CC"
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

  var PARTS = ["walls", "ceiling", "flooring", "doors", "woodwork", "furniture", "accent"];

  var state = Object.assign({}, DEFAULT_PALETTE);
  var customized = {}; // tracks which parts were customized away from original photo
  var activePart = "walls";
  var activeCategory = "";
  var editingPaletteId = null;

  var canvas = document.getElementById("studioCanvas");
  var ctx = canvas.getContext("2d", { willReadFrequently: true });
  var W = canvas.width;
  var H = canvas.height;
  var basePixels = null;
  var maskBuffers = {};
  var studioReady = false;

  function hexToRgb(hex) {
    var clean = String(hex || "#D9D4CC").replace("#", "");
    return [
      parseInt(clean.slice(0, 2), 16) || 0,
      parseInt(clean.slice(2, 4), 16) || 0,
      parseInt(clean.slice(4, 6), 16) || 0
    ];
  }

  function rgbToHsl(r, g, b) {
    r /= 255; g /= 255; b /= 255;
    var max = Math.max(r, g, b), min = Math.min(r, g, b);
    var h = 0, s = 0, l = (max + min) / 2;
    if (max !== min) {
      var d = max - min;
      s = l > 0.5 ? d / (2 - max - min) : d / (max + min);
      if (max === r) h = (g - b) / d + (g < b ? 6 : 0);
      else if (max === g) h = (b - r) / d + 2;
      else h = (r - g) / d + 4;
      h /= 6;
    }
    return [h, s, l];
  }

  function hue2rgb(p, q, t) {
    if (t < 0) t += 1;
    if (t > 1) t -= 1;
    if (t < 1 / 6) return p + (q - p) * 6 * t;
    if (t < 1 / 2) return q;
    if (t < 2 / 3) return p + (q - p) * (2 / 3 - t) * 6;
    return p;
  }

  function hslToRgb(h, s, l) {
    if (s === 0) {
      var v = Math.round(l * 255);
      return [v, v, v];
    }
    var q = l < 0.5 ? l * (1 + s) : l + s - l * s;
    var p = 2 * l - q;
    return [
      Math.round(hue2rgb(p, q, h + 1 / 3) * 255),
      Math.round(hue2rgb(p, q, h) * 255),
      Math.round(hue2rgb(p, q, h - 1 / 3) * 255)
    ];
  }

  function loadImage(src) {
    return new Promise(function (resolve, reject) {
      var img = new Image();
      img.onload = function () { resolve(img); };
      img.onerror = reject;
      img.src = src;
    });
  }

  async function initPhotorealisticStudio() {
    var statusEl = document.getElementById("studioRenderStatus");
    try {
      var basePromise = loadImage("/static/images/studio/room-base.jpg");
      var maskPromises = PARTS.map(function (p) {
        return loadImage("/static/images/studio/mask-" + p + ".png").then(function (img) {
          return { part: p, img: img };
        });
      });

      var baseImg = await basePromise;
      var off = document.createElement("canvas");
      off.width = W;
      off.height = H;
      var octx = off.getContext("2d", { willReadFrequently: true });
      octx.drawImage(baseImg, 0, 0, W, H);
      basePixels = new Uint8ClampedArray(octx.getImageData(0, 0, W, H).data);

      var loadedMasks = await Promise.all(maskPromises);
      loadedMasks.forEach(function (item) {
        octx.clearRect(0, 0, W, H);
        octx.drawImage(item.img, 0, 0, W, H);
        var data = octx.getImageData(0, 0, W, H).data;
        var alpha = new Uint8Array(W * H);
        for (var i = 0; i < W * H; i++) {
          alpha[i] = data[i * 4]; // grayscale mask value 0..255
        }
        maskBuffers[item.part] = alpha;
      });

      studioReady = true;
      if (statusEl) statusEl.textContent = "Photorealistic mode ready";
      renderPhotorealisticRoom();
    } catch (err) {
      if (statusEl) statusEl.textContent = "Preview unavailable";
      console.error("Failed to initialize Colour Studio masks:", err);
    }
  }

  function renderPhotorealisticRoom() {
    if (!studioReady || !basePixels) return;
    var out = new Uint8ClampedArray(basePixels);

    // Precompute target HSL for customized parts
    var activeTransforms = [];
    PARTS.forEach(function (part) {
      if (!customized[part] || !maskBuffers[part]) return;
      var rgb = hexToRgb(state[part]);
      var hsl = rgbToHsl(rgb[0], rgb[1], rgb[2]);
      activeTransforms.push({
        mask: maskBuffers[part],
        h: hsl[0],
        s: hsl[1],
        l: hsl[2]
      });
    });

    if (activeTransforms.length > 0) {
      var total = W * H;
      for (var t = 0; t < activeTransforms.length; t++) {
        var tr = activeTransforms[t];
        var mask = tr.mask;
        var th = tr.h, ts = tr.s, tl = tr.l;
        var lumScale = 0.55 + 0.85 * tl;

        for (var i = 0; i < total; i++) {
          var m = mask[i];
          if (m < 3) continue;
          var a = m / 255;
          var idx = i * 4;
          var r = basePixels[idx], g = basePixels[idx + 1], b = basePixels[idx + 2];
          var lum = (0.299 * r + 0.587 * g + 0.114 * b) / 255;
          var outL = lum * lumScale;
          if (outL < 0.04) outL = 0.04;
          if (outL > 0.96) outL = 0.96;

          var nr, ng, nb;
          if (ts === 0) {
            var gray = Math.round(outL * 255);
            nr = gray; ng = gray; nb = gray;
          } else {
            var q = outL < 0.5 ? outL * (1 + ts) : outL + ts - outL * ts;
            var p = 2 * outL - q;
            nr = Math.round(hue2rgb(p, q, th + 1 / 3) * 255);
            ng = Math.round(hue2rgb(p, q, th) * 255);
            nb = Math.round(hue2rgb(p, q, th - 1 / 3) * 255);
          }

          var inv = 1 - a;
          out[idx] = Math.round(r * inv + nr * a);
          out[idx + 1] = Math.round(g * inv + ng * a);
          out[idx + 2] = Math.round(b * inv + nb * a);
        }
      }
    }

    ctx.putImageData(new ImageData(out, W, H), 0, 0);
  }

  function updatePreview() {
    renderPhotorealisticRoom();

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
            applyColourToActivePart(hexVal, false);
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

  function applyColourToActivePart(hex, refreshHarmonies) {
    var clean = String(hex || "").trim().toUpperCase();
    if (!clean.startsWith("#")) clean = "#" + clean;
    if (!/^#[0-9A-F]{6}$/.test(clean)) return;
    state[activePart] = clean;
    customized[activePart] = true;
    document.getElementById("customColorPicker").value = clean;
    document.getElementById("customHexInput").value = clean;
    updatePreview();
    if (refreshHarmonies) {
      loadHarmonies(clean);
    }
  }

  document.getElementById("partTabs").addEventListener("click", function (e) {
    var btn = e.target.closest(".part-tab");
    if (!btn) return;
    activePart = btn.dataset.part;
    document.getElementById("customColorPicker").value = state[activePart];
    document.getElementById("customHexInput").value = state[activePart];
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
    customized = {};
    editingPaletteId = null;
    document.getElementById("paletteNameInput").value = "";
    document.getElementById("customColorPicker").value = state[activePart];
    document.getElementById("customHexInput").value = state[activePart];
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
      PARTS.forEach(function (p) { customized[p] = true; });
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
          PARTS.forEach(function (p) { customized[p] = true; });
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
  initPhotorealisticStudio();
})();
