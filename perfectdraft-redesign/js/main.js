(function () {
  var reduceMotion = window.matchMedia("(prefers-reduced-motion: reduce)");
  var header = document.querySelector("[data-header]");
  var toggle = document.querySelector("[data-nav-toggle]");
  var panel = document.querySelector("[data-nav-panel]");
  var heroVideo = document.querySelector(".hero__video");

  if (heroVideo) {
    function playHero() {
      heroVideo.muted = true;
      heroVideo.defaultMuted = true;
      heroVideo.setAttribute("muted", "");
      heroVideo.playsInline = true;
      var p = heroVideo.play();
      if (p && typeof p.catch === "function") {
        p.catch(function () {});
      }
    }

    /* Do not tie hero background to prefers-reduced-motion — Windows often has it on,
       which made the clip stay paused. Decorative, muted autoplay is widely allowed. */
    playHero();
    heroVideo.addEventListener("loadeddata", playHero);
    heroVideo.addEventListener("canplay", playHero);
    document.addEventListener(
      "click",
      function () {
        playHero();
      },
      { once: true, passive: true }
    );
    document.addEventListener(
      "touchstart",
      function () {
        playHero();
      },
      { once: true, passive: true }
    );
    document.addEventListener("visibilitychange", function () {
      if (document.visibilityState === "visible") {
        playHero();
      }
    });
  }

  if (!toggle || !panel) return;

  function setOpen(open) {
    toggle.setAttribute("aria-expanded", open ? "true" : "false");
    panel.classList.toggle("is-open", open);
    document.body.classList.toggle("nav-open", open);
  }

  toggle.addEventListener("click", function () {
    var expanded = toggle.getAttribute("aria-expanded") === "true";
    setOpen(!expanded);
  });

  panel.addEventListener("click", function (e) {
    var t = e.target;
    if (t && t.closest && t.closest("a")) {
      setOpen(false);
    }
  });

  window.addEventListener("keydown", function (e) {
    if (e.key === "Escape") setOpen(false);
  });

  if (header && !reduceMotion.matches) {
    var onScroll = function () {
      header.classList.toggle("is-scrolled", window.scrollY > 96);
    };
    onScroll();
    window.addEventListener("scroll", onScroll, { passive: true });
  }
})();
