// Progressive enhancement: the mobile nav collapse only applies once this
// script has run (the CSS is scoped to html.js), so a JS-disabled phone keeps
// the wrapped, always-visible pills.
document.documentElement.classList.add("js")

const header = document.querySelector(".nav-bar")
const menuToggle = document.querySelector(".nav-menu-toggle")

menuToggle.addEventListener("click", () => {
  const open = header.classList.toggle("menu-open")
  menuToggle.setAttribute("aria-expanded", String(open))
})

// Close the menu as soon as a destination is chosen.
for (const pill of document.querySelectorAll(".nav-pills .nav-pill")) {
  pill.addEventListener("click", () => {
    header.classList.remove("menu-open")
    menuToggle.setAttribute("aria-expanded", "false")
  })
}

// Extend the static copyright range once the calendar moves past 2026.
const year = new Date().getFullYear()
if (year > 2026) {
  for (const el of document.querySelectorAll(".copyright")) {
    el.textContent = `© 2026–${year} Jacek Furmankiewicz`
  }
}
