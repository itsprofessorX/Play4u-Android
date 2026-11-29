(function() {
  const tabButtons = document.querySelectorAll(".tab-btn");
  const previewImg = document.getElementById("devicePreviewImg");

  tabButtons.forEach((btn) => {
    btn.addEventListener("click", () => {
      tabButtons.forEach((b) => {
        b.classList.remove("active");
        b.setAttribute("aria-selected", "false");
      });
      btn.classList.add("active");
      btn.setAttribute("aria-selected", "true");

      if (previewImg && btn.dataset.screen) {
        previewImg.classList.remove("screen-swapping");
        void previewImg.offsetWidth;
        previewImg.src = btn.dataset.screen;
        previewImg.alt = btn.dataset.alt || "Play4u Screen Preview";
        previewImg.classList.add("screen-swapping");
      }
    });
  });

  const revealBlocks = document.querySelectorAll(".reveal-block");
  if ("IntersectionObserver" in window) {
    const observer = new IntersectionObserver(
      (entries) => {
        entries.forEach((entry) => {
          if (entry.isIntersecting) {
            entry.target.classList.add("is-visible");
            observer.unobserve(entry.target);
          }
        });
      },
      { threshold: 0.12 }
    );
    revealBlocks.forEach((el) => observer.observe(el));
  } else {
    revealBlocks.forEach((el) => el.classList.add("is-visible"));
  }
})();
