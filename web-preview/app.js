"use strict";

/* Same colour math as the Android app (PaperFilterMath.kt). */
var PRESETS = {
  white: {
    name: "White Paper",
    warmth: 0.22,
    intensity: 0.28,
    grain: 0.35,
    dim: 0.05,
    desc: "Clean, neutral paper with a mild warm tint."
  },
  cream: {
    name: "Cream",
    warmth: 0.55,
    intensity: 0.4,
    grain: 0.5,
    dim: 0.1,
    desc: "Warm reading paper — the everyday default."
  },
  kraft: {
    name: "Kraft",
    warmth: 0.8,
    intensity: 0.5,
    grain: 0.65,
    dim: 0.15,
    desc: "Cozy brown paper for long reading sessions."
  },
  graphite: {
    name: "Graphite",
    warmth: 0.45,
    intensity: 0.6,
    grain: 0.3,
    dim: 0.45,
    desc: "Dark, low-glare paper for night use."
  }
};

var state = {
  warmth: 0.55,
  intensity: 0.4,
  grain: 0.5,
  dim: 0.1,
  preset: "cream"
};

function clamp(v, min, max) {
  return Math.min(max, Math.max(min, v));
}

function tintColor(w) {
  var green = Math.round(255 * (1 - 0.3 * w));
  var blue = Math.round(255 * (1 - 0.78 * w));
  return "rgb(255, " + green + ", " + blue + ")";
}

function eachLayer(name, fn) {
  var nodes = document.querySelectorAll('[data-layer="' + name + '"]');
  for (var i = 0; i < nodes.length; i++) fn(nodes[i]);
}

function render() {
  eachLayer("tint", function (el) {
    el.style.backgroundColor = tintColor(state.warmth);
    el.style.opacity = String(state.intensity);
  });
  eachLayer("dim", function (el) {
    el.style.opacity = String(state.dim);
  });
  eachLayer("grain", function (el) {
    el.style.opacity = String(state.grain * 0.5);
  });

  var params = ["warmth", "intensity", "grain", "dim"];
  params.forEach(function (p) {
    var out = document.querySelector('[data-out="' + p + '"]');
    var slider = document.querySelector('[data-param="' + p + '"]');
    var pct = Math.round(state[p] * 100);
    if (out) out.textContent = pct + "%";
    if (slider && Number(slider.value) !== pct) slider.value = String(pct);
  });

  var chips = document.querySelectorAll(".chip");
  for (var i = 0; i < chips.length; i++) {
    var key = chips[i].getAttribute("data-preset");
    chips[i].setAttribute("aria-pressed", key === state.preset ? "true" : "false");
  }

  var preset = PRESETS[state.preset];
  var desc = document.getElementById("presetDesc");
  var meta = document.getElementById("metaPreset");
  if (desc && preset) desc.textContent = preset.desc;
  if (meta && preset) meta.textContent = preset.name;
}

function buildChips() {
  var wrap = document.getElementById("presets");
  if (!wrap) return;
  Object.keys(PRESETS).forEach(function (key) {
    var preset = PRESETS[key];
    var btn = document.createElement("button");
    btn.type = "button";
    btn.className = "chip";
    btn.setAttribute("data-preset", key);
    btn.setAttribute("aria-pressed", "false");
    btn.textContent = preset.name;
    btn.addEventListener("click", function () {
      state.warmth = preset.warmth;
      state.intensity = preset.intensity;
      state.grain = preset.grain;
      state.dim = preset.dim;
      state.preset = key;
      render();
    });
    wrap.appendChild(btn);
  });
}

function bindSliders() {
  var sliders = document.querySelectorAll('input[type="range"][data-param]');
  for (var i = 0; i < sliders.length; i++) {
    sliders[i].addEventListener("input", function (e) {
      var param = e.target.getAttribute("data-param");
      state[param] = clamp(Number(e.target.value) / 100, 0, param === "dim" ? 0.75 : 1);
      state.preset = null;
      render();
    });
  }
}

function bindPageOverlay() {
  var toggle = document.getElementById("applyPage");
  var overlay = document.getElementById("pageOverlay");
  if (!toggle || !overlay) return;
  toggle.addEventListener("change", function () {
    overlay.classList.toggle("on", toggle.checked);
    overlay.setAttribute("aria-hidden", toggle.checked ? "false" : "true");
    document.body.classList.toggle("filtering", toggle.checked);
  });
}

function bindFullscreen() {
  var btn = document.getElementById("fullscreen");
  if (!btn) return;
  btn.addEventListener("click", function () {
    if (document.fullscreenElement) {
      document.exitFullscreen();
    } else if (document.documentElement.requestFullscreen) {
      document.documentElement.requestFullscreen();
    }
  });
  document.addEventListener("fullscreenchange", function () {
    btn.textContent = document.fullscreenElement ? "Exit fullscreen" : "Fullscreen";
  });
}

buildChips();
bindSliders();
bindPageOverlay();
bindFullscreen();
render();
