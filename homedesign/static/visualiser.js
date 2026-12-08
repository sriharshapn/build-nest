(function () {
  var beforeCanvas = document.getElementById("visBeforeCanvas");
  var afterCanvas = document.getElementById("visAfterCanvas");
  var bCtx = beforeCanvas.getContext("2d", { willReadFrequently: true });
  var aCtx = afterCanvas.getContext("2d", { willReadFrequently: true });
  var W = beforeCanvas.width;
  var H = beforeCanvas.height;

  var basePixels = null;
  var usingSampleRoom = true;
  var maskBuffers = {};
  var currentPalette = {
    wall: document.getElementById("visWallColor").value || "#D9D4CC",
    ceiling: "#F4F2EE",
    floor: "#B9A58C",
    wood: "#8A6A4A",
    accent: document.getElementById("visAccentColor").value || "#2F6F6A"
  };

  function hexToRgb(hex) {
    var c = String(hex || "#D9D4CC").replace("#", "");
    return [parseInt(c.slice(0, 2), 16) || 0, parseInt(c.slice(2, 4), 16) || 0, parseInt(c.slice(4, 6), 16) || 0];
  }

  function rgbToHsl(r, g, b) {
    r /= 255; g /= 255; b /= 255;
    var max = Math.max(r, g, b), min = Math.min(r, g, b), h = 0, s = 0, l = (max + min) / 2;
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
    if (t < 0) t += 1; if (t > 1) t -= 1;
    if (t < 1 / 6) return p + (q - p) * 6 * t;
    if (t < 1 / 2) return q;
    if (t < 2 / 3) return p + (q - p) * (2 / 3 - t) * 6;
    return p;
  }

  function loadImg(src) {
    return new Promise(function (resolve, reject) {
      var im = new Image();
      im.onload = function () { resolve(im); };
      im.onerror = reject;
      im.src = src;
    });
  }

  function drawCover(ctx, img) {
    var scale = Math.max(W / img.width, H / img.height);
    var dw = img.width * scale, dh = img.height * scale;
    var dx = (W - dw) / 2, dy = (H - dh) / 2;
    ctx.clearRect(0, 0, W, H);
    ctx.drawImage(img, dx, dy, dw, dh);
  }

  function renderVisualisedRoom() {
    if (!basePixels) return;
    var out = new Uint8ClampedArray(basePixels);
    var total = W * H;

    if (usingSampleRoom && maskBuffers.walls) {
      var regionMap = [
        { mask: maskBuffers.walls, hex: currentPalette.wall },
        { mask: maskBuffers.accent, hex: currentPalette.accent },
        { mask: maskBuffers.ceiling, hex: currentPalette.ceiling },
        { mask: maskBuffers.flooring, hex: currentPalette.floor },
        { mask: maskBuffers.woodwork, hex: currentPalette.wood },
        { mask: maskBuffers.furniture, hex: currentPalette.accent }
      ];
      regionMap.forEach(function (rm) {
        if (!rm.mask) return;
        var rgb = hexToRgb(rm.hex);
        var hsl = rgbToHsl(rgb[0], rgb[1], rgb[2]);
        var th = hsl[0], ts = hsl[1], tl = hsl[2];
        var lumScale = 0.55 + 0.85 * tl;
        for (var i = 0; i < total; i++) {
          var m = rm.mask[i];
          if (m < 3) continue;
          var a = m / 255;
          var idx = i * 4;
          var r = basePixels[idx], g = basePixels[idx + 1], b = basePixels[idx + 2];
          var lum = (0.299 * r + 0.587 * g + 0.114 * b) / 255;
          var outL = Math.max(0.04, Math.min(0.96, lum * lumScale));
          var nr, ng, nb;
          if (ts === 0) {
            nr = ng = nb = Math.round(outL * 255);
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
      });
    } else {
      // Uploaded photo: strong luminance-preserving wall/ceiling colorization + accent tint
      var rgbW = hexToRgb(currentPalette.wall);
      var hslW = rgbToHsl(rgbW[0], rgbW[1], rgbW[2]);
      var rgbA = hexToRgb(currentPalette.accent);
      var hslA = rgbToHsl(rgbA[0], rgbA[1], rgbA[2]);

      for (var i = 0; i < total; i++) {
        var idx = i * 4;
        var r = basePixels[idx], g = basePixels[idx + 1], b = basePixels[idx + 2];
        var pHsl = rgbToHsl(r, g, b);
        var lum = (0.299 * r + 0.587 * g + 0.114 * b) / 255;

        // Skip blown-out window light (>0.94) and deep pure-black shadows (<0.06)
        if (lum > 0.94 || lum < 0.06) continue;

        // Neutral surfaces (walls, ceiling, trim) have low saturation; coloured objects use accent
        var isNeutral = pHsl[1] < 0.25;
        var targetH = isNeutral ? hslW[0] : hslA[0];
        var targetS = isNeutral ? hslW[1] : Math.min(1, hslA[1] * 0.85);
        var targetL = isNeutral ? hslW[2] : hslA[2];
        var strength = isNeutral ? 0.68 : 0.35;

        var outL = Math.max(0.05, Math.min(0.95, lum * (0.55 + 0.85 * targetL)));
        var nr, ng, nb;
        if (targetS === 0) {
          nr = ng = nb = Math.round(outL * 255);
        } else {
          var q = outL < 0.5 ? outL * (1 + targetS) : outL + targetS - outL * targetS;
          var p = 2 * outL - q;
          nr = Math.round(hue2rgb(p, q, targetH + 1 / 3) * 255);
          ng = Math.round(hue2rgb(p, q, targetH) * 255);
          nb = Math.round(hue2rgb(p, q, targetH - 1 / 3) * 255);
        }
        out[idx] = Math.round(r * (1 - strength) + nr * strength);
        out[idx + 1] = Math.round(g * (1 - strength) + ng * strength);
        out[idx + 2] = Math.round(b * (1 - strength) + nb * strength);
      }
    }

    aCtx.putImageData(new ImageData(out, W, H), 0, 0);
  }

  function updatePaletteStrip() {
    var strip = document.getElementById("visPaletteStrip");
    var entries = [
      ["Wall", currentPalette.wall],
      ["Ceiling", currentPalette.ceiling],
      ["Floor", currentPalette.floor],
      ["Woodwork", currentPalette.wood],
      ["Accent", currentPalette.accent]
    ];
    strip.innerHTML = entries.map(function (e) {
      return "<div><i style='background:" + e[1] + "'></i><span>" + e[0] + "<br><small>" + e[1] + "</small></span></div>";
    }).join("");
  }

  function updatePrompt() {
    var room = document.getElementById("visRoomType").value;
    var style = document.getElementById("visStyle").value;
    var floor = document.getElementById("visFlooring").value;
    var area = document.getElementById("visAreaSqFt").value || "240";
    var notes = document.getElementById("visNotes").value.trim();
    var prompt = "Photorealistic architectural interior photograph of a " + style + " Indian residential " +
      room.toLowerCase() + " (~" + area + " sq.ft.), featuring " + currentPalette.wall + " walls, " +
      currentPalette.ceiling + " ceiling, " + floor.toLowerCase() + " (" + currentPalette.floor + "), " +
      currentPalette.wood + " woodwork, and " + currentPalette.accent + " accent seating, natural daylight, warm recessed lighting" +
      (notes ? ", " + notes : "") + ".";
    document.getElementById("visPromptBox").value = prompt;
  }

  async function runVisualiser() {
    var room = document.getElementById("visRoomType").value;
    var style = document.getElementById("visStyle").value;
    var wall = document.getElementById("visWallColor").value;
    var accent = document.getElementById("visAccentColor").value;
    var floor = document.getElementById("visFlooring").value;
    var area = Number(document.getElementById("visAreaSqFt").value) || 240;
    var notes = document.getElementById("visNotes").value;

    document.getElementById("visAfterLabel").textContent = style + " Visualised";
    document.getElementById("visStatus").textContent = "Generating...";

    try {
      var res = await fetch("/api/ai/visualize-room", {
        method: "POST",
        headers: { "Content-Type": "application/json" },
        body: JSON.stringify({ roomType: room, style: style, wallColour: wall, flooringType: floor, notes: notes })
      });
      var json = await res.json();
      var data = json.data || {};
      window.__visLastMode = data.mode || "RULE_BASED_FALLBACK";
      if (data.palette) {
        currentPalette = Object.assign({}, data.palette, { wall: wall, accent: accent });
      }
      var listEl = document.getElementById("visSuggestionsList");
      listEl.innerHTML = (data.redesignSuggestions || []).map(function (s) { return "<li>" + s + "</li>"; }).join("");
    } catch (e) {
      console.error(e);
    }

    updatePaletteStrip();
    updatePrompt();
    renderVisualisedRoom();
    loadBudgetEstimate(area, style);
    loadMatchingProducts();
    document.getElementById("visStatus").textContent =
      (window.__visLastMode === "GEMINI_AI") ? "Visualised with Gemini 3.8 Flash" : "Visualisation ready";
  }

  async function loadBudgetEstimate(area, style) {
    var tier = (style === "Luxury") ? "LUXURY" : (style === "Minimal" ? "ECONOMY" : "STANDARD");
    try {
      var res = await fetch("/api/ai/estimate-budget", {
        method: "POST",
        headers: { "Content-Type": "application/json" },
        body: JSON.stringify({ builtUpAreaSqFt: Math.max(80, area), floors: 1, finishQuality: tier })
      });
      var json = await res.json();
      var d = json.data || {};
      var br = d.costBreakdownInr || {};
      var interiorShare = Math.round(Number(d.estimatedTotalCostInr || 0) * 0.35);
      document.getElementById("visBudgetBox").innerHTML =
        "<strong>Approx. Interior Makeover (" + area + " sq.ft.): ₹" + interiorShare.toLocaleString("en-IN") + "</strong><br>" +
        "<small>Flooring: ₹" + Number(br.flooringAndTiles || 0).toLocaleString("en-IN") +
        " · Electrical/Lighting: ₹" + Number(br.electricalAndPlumbing || 0).toLocaleString("en-IN") + "</small>";
    } catch (e) {
      document.getElementById("visBudgetBox").textContent = "Estimate unavailable.";
    }
  }

  async function loadMatchingProducts() {
    var box = document.getElementById("visProductsList");
    try {
      var res = await fetch("/api/products/filter?size=4");
      var json = await res.json();
      var items = (json.data && json.data.content) || [];
      box.innerHTML = items.slice(0, 4).map(function (p) {
        return "<div class='saved-item'><div><strong>" + p.productName + "</strong><br><small class='meta'>" +
          p.brand + " · " + p.category + "</small></div><strong>₹" + Number(p.price).toLocaleString("en-IN") + " / " + p.unit + "</strong></div>";
      }).join("");
    } catch (e) {
      box.innerHTML = "<p class='meta'>Could not load matching products.</p>";
    }
  }

  function setSliderPercent(pct) {
    var clamped = Math.max(0, Math.min(100, pct));
    document.getElementById("visCompareSlider").value = clamped;
    document.getElementById("visDivider").style.left = clamped + "%";
    document.getElementById("visAfterCanvas").style.clipPath = "inset(0 0 0 " + clamped + "%)";
  }

  document.getElementById("visCompareSlider").addEventListener("input", function () {
    setSliderPercent(Number(this.value));
  });

  var dragging = false;
  var wrap = document.getElementById("visCompareWrap");
  wrap.addEventListener("pointerdown", function (e) { dragging = true; moveFromEvent(e); });
  window.addEventListener("pointermove", function (e) { if (dragging) moveFromEvent(e); });
  window.addEventListener("pointerup", function () { dragging = false; });
  function moveFromEvent(e) {
    var rect = wrap.getBoundingClientRect();
    setSliderPercent(((e.clientX - rect.left) / rect.width) * 100);
  }

  async function loadSampleRoom() {
    usingSampleRoom = true;
    var baseImg = await loadImg("/static/images/studio/room-base.jpg");
    drawCover(bCtx, baseImg);
    basePixels = new Uint8ClampedArray(bCtx.getImageData(0, 0, W, H).data);

    var parts = ["walls", "accent", "ceiling", "flooring", "woodwork", "furniture"];
    var off = document.createElement("canvas");
    off.width = W; off.height = H;
    var octx = off.getContext("2d", { willReadFrequently: true });
    await Promise.all(parts.map(async function (p) {
      var mImg = await loadImg("/static/images/studio/mask-" + p + ".png");
      octx.clearRect(0, 0, W, H);
      octx.drawImage(mImg, 0, 0, W, H);
      var data = octx.getImageData(0, 0, W, H).data;
      var buf = new Uint8Array(W * H);
      for (var i = 0; i < W * H; i++) buf[i] = data[i * 4];
      maskBuffers[p] = buf;
    }));
    runVisualiser();
  }

  document.getElementById("visPhotoUpload").addEventListener("change", function () {
    var file = this.files && this.files[0];
    if (!file) return;
    var reader = new FileReader();
    reader.onload = async function () {
      usingSampleRoom = false;
      var img = await loadImg(reader.result);
      drawCover(bCtx, img);
      basePixels = new Uint8ClampedArray(bCtx.getImageData(0, 0, W, H).data);
      runVisualiser();
    };
    reader.readAsDataURL(file);
  });

  document.getElementById("btnUseDefaultRoom").addEventListener("click", loadSampleRoom);
  document.getElementById("btnRunVisualiser").addEventListener("click", runVisualiser);

  document.getElementById("visWallColor").addEventListener("input", function () {
    currentPalette.wall = this.value.toUpperCase();
    updatePaletteStrip();
    updatePrompt();
    renderVisualisedRoom();
  });

  document.getElementById("visAccentColor").addEventListener("input", function () {
    currentPalette.accent = this.value.toUpperCase();
    updatePaletteStrip();
    updatePrompt();
    renderVisualisedRoom();
  });

  document.getElementById("visStyle").addEventListener("change", runVisualiser);
  document.getElementById("visRoomType").addEventListener("change", runVisualiser);

  document.getElementById("visDesignSelect").addEventListener("change", function () {
    var opt = this.options[this.selectedIndex];
    if (!opt || !opt.value) return;
    document.getElementById("visRoomType").value = opt.dataset.room;
    document.getElementById("visStyle").value = opt.dataset.style;
    document.getElementById("visWallColor").value = opt.dataset.wall;
    document.getElementById("visAccentColor").value = opt.dataset.accent;
    currentPalette = {
      wall: opt.dataset.wall,
      ceiling: opt.dataset.ceiling,
      floor: opt.dataset.floor,
      wood: opt.dataset.wood,
      accent: opt.dataset.accent
    };
    runVisualiser();
  });

  document.getElementById("btnCopyPrompt").addEventListener("click", function () {
    var box = document.getElementById("visPromptBox");
    box.select();
    navigator.clipboard && navigator.clipboard.writeText(box.value);
    this.textContent = "Copied!";
    var btn = this;
    setTimeout(function () { btn.textContent = "Copy Prompt"; }, 1500);
  });

  document.getElementById("btnVisSavePalette").addEventListener("click", async function () {
    var name = document.getElementById("visSaveName").value.trim() ||
      (document.getElementById("visStyle").value + " Visualised " + document.getElementById("visRoomType").value);
    var res = await fetch("/api/palettes", {
      method: "POST",
      headers: { "Content-Type": "application/json" },
      body: JSON.stringify({
        paletteName: name,
        roomType: document.getElementById("visRoomType").value,
        interiorStyle: document.getElementById("visStyle").value,
        budget: 200000,
        wallsHex: currentPalette.wall,
        ceilingHex: currentPalette.ceiling,
        flooringHex: currentPalette.floor,
        doorsHex: currentPalette.wood,
        woodworkHex: currentPalette.wood,
        furnitureHex: currentPalette.accent,
        accentHex: currentPalette.accent
      })
    });
    if (res.ok) {
      this.textContent = "Saved!";
      var btn = this;
      setTimeout(function () { btn.textContent = "Save to My Palettes"; }, 1800);
    }
  });

  setSliderPercent(50);
  loadSampleRoom();
})();
