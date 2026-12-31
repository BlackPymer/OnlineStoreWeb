(() => {
    "use strict";

    const navToggle = document.querySelector("[data-nav-toggle]");
    const nav = document.getElementById("main-nav");

    if (navToggle && nav) {
        navToggle.addEventListener("click", () => {
            const isOpen = nav.classList.toggle("is-open");
            navToggle.classList.toggle("is-active", isOpen);
            navToggle.setAttribute("aria-expanded", String(isOpen));
        });
    }

    document.querySelectorAll("[data-dismiss]").forEach((button) => {
        button.addEventListener("click", () => {
            const alert = button.closest(".alert");
            if (alert) {
                alert.remove();
            }
        });
    });

    document.querySelectorAll("[data-qty-step]").forEach((button) => {
        button.addEventListener("click", () => {
            const control = button.closest(".qty-control");
            const input = control ? control.querySelector("input[type='number']") : null;
            if (!input) {
                return;
            }
            const min = Number(input.min || 1);
            const max = Number(input.max || 100);
            const current = Number(input.value || min);
            const step = Number(button.dataset.qtyStep || 1);
            const next = Math.min(max, Math.max(min, current + step));
            input.value = String(next);
            input.dispatchEvent(new Event("change", { bubbles: true }));
        });
    });

    document.querySelectorAll("form[data-confirm]").forEach((form) => {
        form.addEventListener("submit", (event) => {
            if (!window.confirm(form.dataset.confirm || "Вы уверены?")) {
                event.preventDefault();
            }
        });
    });
})();
