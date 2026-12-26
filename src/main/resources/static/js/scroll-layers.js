const layers = document.querySelectorAll(".hero, .page-sections > .section");

function updateLayerPositions() {
    const viewportHeight = document.documentElement.clientHeight;
    layers.forEach((layer) => {
        layer.style.setProperty("--layer-top", `${Math.min(0, viewportHeight - layer.offsetHeight)}px`);
    });
}

if (layers.length) {
    layers.forEach((layer) => layer.classList.add("scroll-layer"));
    updateLayerPositions();
    window.addEventListener("resize", updateLayerPositions);
    window.addEventListener("load", updateLayerPositions);

    if ("ResizeObserver" in window) {
        const observer = new ResizeObserver(updateLayerPositions);
        layers.forEach((layer) => observer.observe(layer));
    }
}
