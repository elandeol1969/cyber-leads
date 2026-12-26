const rollingTitles = document.querySelectorAll(".rolling-title");

function updateRollingDepth() {
    rollingTitles.forEach((title) => {
        title.style.setProperty("--rolling-depth", `${title.offsetHeight / 2}px`);
    });
}

if (rollingTitles.length) {
    updateRollingDepth();
    rollingTitles.forEach((title) => title.classList.add("is-ready"));
    window.addEventListener("resize", updateRollingDepth);
    window.addEventListener("load", updateRollingDepth);

    if ("ResizeObserver" in window) {
        const resizeObserver = new ResizeObserver(updateRollingDepth);
        rollingTitles.forEach((title) => resizeObserver.observe(title));
    }

    if ("IntersectionObserver" in window) {
        const intersectionObserver = new IntersectionObserver((entries) => {
            entries.forEach((entry) => {
                entry.target.classList.toggle("is-visible", entry.isIntersecting);
            });
        }, { threshold: 0.5 });
        rollingTitles.forEach((title) => intersectionObserver.observe(title));
    } else {
        rollingTitles.forEach((title) => title.classList.add("is-visible"));
    }
}
