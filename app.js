(() => {
  const translations = {
    ar: {
      tagline: "مشغل صوتيات محلي احترافي",
      themeBtnDark: "الوضع الداكن",
      themeBtnLight: "الوضع الفاتح",
      playerTitle: "مشغل الصوت المحلي",
      noTrack: "اختر ملفًا صوتيًا من جهازك للتشغيل",
      chooseFile: "اختيار ملف صوتي",
      play: "تشغيل",
      pause: "إيقاف مؤقت",
      eqTitle: "معادل الصوت",
      footerText: "© 2026 AUDIO PRO — يعمل دون إنترنت بالكامل",
      otherLang: "English"
    },
    en: {
      tagline: "Professional Local Audio Player",
      themeBtnDark: "Dark Mode",
      themeBtnLight: "Light Mode",
      playerTitle: "Local Audio Player",
      noTrack: "Select a local audio file to start playback",
      chooseFile: "Choose Audio File",
      play: "Play",
      pause: "Pause",
      eqTitle: "Equalizer",
      footerText: "© 2026 AUDIO PRO — 100% Offline",
      otherLang: "العربية"
    }
  };

  const presets = {
    flat: [0, 0, 0, 0, 0],
    rock: [5, 3, -1, 3, 5],
    pop: [-1, 3, 5, 2, -1],
    jazz: [4, 2, -2, 2, 4],
    classical: [5, 3, -1, 2, 5],
    bass: [8, 5, 1, 0, -1]
  };

  const frequencies = ["60Hz", "230Hz", "910Hz", "3.6kHz", "14kHz"];

  let currentLang = "ar";
  let currentBands = [...presets.flat];
  let currentObjectUrl = null;
  let animFrameId = null;

  const audioInput = document.getElementById("audioInput");
  const audioPlayer = document.getElementById("audioPlayer");
  const playPauseBtn = document.getElementById("playPauseBtn");
  const trackTitle = document.getElementById("trackTitle");
  const langToggle = document.getElementById("langToggle");
  const themeToggle = document.getElementById("themeToggle");
  const presetButtons = document.getElementById("presetButtons");
  const eqBandsEl = document.getElementById("eqBands");
  const waveCanvas = document.getElementById("waveCanvas");
  const ctx = waveCanvas ? waveCanvas.getContext("2d") : null;

  function renderEqBands() {
    if (!eqBandsEl) return;
    eqBandsEl.innerHTML = "";
    frequencies.forEach((freq, idx) => {
      const col = document.createElement("div");
      col.className = "band-col";

      const valLabel = document.createElement("span");
      valLabel.className = "band-value";
      valLabel.textContent = formatDb(currentBands[idx]);

      const slider = document.createElement("input");
      slider.type = "range";
      slider.min = "-12";
      slider.max = "12";
      slider.step = "1";
      slider.value = String(currentBands[idx]);
      slider.setAttribute("aria-label", freq);
      slider.addEventListener("input", (e) => {
        currentBands[idx] = Number(e.target.value);
        valLabel.textContent = formatDb(currentBands[idx]);
      });

      const freqLabel = document.createElement("span");
      freqLabel.className = "band-label";
      freqLabel.textContent = freq;

      col.appendChild(valLabel);
      col.appendChild(slider);
      col.appendChild(freqLabel);
      eqBandsEl.appendChild(col);
    });
  }

  function formatDb(value) {
    return value > 0 ? `+${value}dB` : `${value}dB`;
  }

  function applyLanguage(lang) {
    currentLang = lang;
    const dict = translations[lang];
    document.documentElement.lang = lang;
    document.documentElement.dir = lang === "ar" ? "rtl" : "ltr";

    document.querySelectorAll("[data-i18n]").forEach((el) => {
      const key = el.getAttribute("data-i18n");
      if (key && dict[key]) {
        el.textContent = dict[key];
      }
    });

    if (langToggle) {
      langToggle.textContent = dict.otherLang;
    }
    updateThemeButtonText();
    updatePlayButtonText();
  }

  function updateThemeButtonText() {
    if (!themeToggle) return;
    const dict = translations[currentLang];
    const isLight = document.body.classList.contains("theme-light");
    themeToggle.textContent = isLight ? dict.themeBtnDark : dict.themeBtnLight;
  }

  function updatePlayButtonText() {
    if (!playPauseBtn || !audioPlayer) return;
    const dict = translations[currentLang];
    playPauseBtn.textContent = audioPlayer.paused ? dict.play : dict.pause;
  }

  function drawWave(time) {
    if (!ctx || !waveCanvas) return;
    const w = waveCanvas.width;
    const h = waveCanvas.height;
    ctx.clearRect(0, 0, w, h);

    const bars = 32;
    const step = w / bars;
    const barW = Math.max(4, step * 0.48);
    const active = audioPlayer && !audioPlayer.paused;
    const accent = getComputedStyle(document.body).getPropertyValue("--emerald").trim() || "#00e676";

    ctx.fillStyle = accent;
    for (let i = 0; i < bars; i++) {
      const wave = active
        ? 0.25 + 0.7 * Math.abs(Math.sin(time * 0.004 + i * 0.45))
        : 0.2 + 0.28 * Math.abs(Math.sin(i * 0.6));
      const barH = h * wave;
      const x = i * step + (step - barW) / 2;
      const y = (h - barH) / 2;
      ctx.beginPath();
      ctx.roundRect(x, y, barW, barH, barW / 2);
      ctx.fill();
    }
    animFrameId = requestAnimationFrame(drawWave);
  }

  if (langToggle) {
    langToggle.addEventListener("click", () => {
      applyLanguage(currentLang === "ar" ? "en" : "ar");
    });
  }

  if (themeToggle) {
    themeToggle.addEventListener("click", () => {
      document.body.classList.toggle("theme-light");
      document.body.classList.toggle("theme-dark");
      updateThemeButtonText();
    });
  }

  if (presetButtons) {
    presetButtons.addEventListener("click", (e) => {
      const btn = e.target.closest("[data-preset]");
      if (!btn) return;
      const key = btn.getAttribute("data-preset");
      if (!presets[key]) return;

      presetButtons.querySelectorAll(".chip").forEach((c) => c.classList.remove("active"));
      btn.classList.add("active");
      currentBands = [...presets[key]];
      renderEqBands();
    });
  }

  if (audioInput && audioPlayer) {
    audioInput.addEventListener("change", () => {
      const file = audioInput.files && audioInput.files[0];
      if (!file) return;
      if (currentObjectUrl) {
        URL.revokeObjectURL(currentObjectUrl);
      }
      currentObjectUrl = URL.createObjectURL(file);
      audioPlayer.src = currentObjectUrl;
      if (trackTitle) trackTitle.textContent = file.name;
      if (playPauseBtn) playPauseBtn.disabled = false;
      audioPlayer.play().catch(() => {});
    });
  }

  if (playPauseBtn && audioPlayer) {
    playPauseBtn.addEventListener("click", () => {
      if (audioPlayer.paused) {
        audioPlayer.play().catch(() => {});
      } else {
        audioPlayer.pause();
      }
    });
    audioPlayer.addEventListener("play", updatePlayButtonText);
    audioPlayer.addEventListener("pause", updatePlayButtonText);
    audioPlayer.addEventListener("ended", updatePlayButtonText);
  }

  renderEqBands();
  applyLanguage("ar");
  if (!animFrameId) {
    animFrameId = requestAnimationFrame(drawWave);
  }
})();
