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

// Copy control: puts the code snippet next to the button on the clipboard.
function copyText(text) {
  if (navigator.clipboard && window.isSecureContext) {
    return navigator.clipboard.writeText(text)
  }
  // Insecure context (the local file:// preview): fall back to a temporary selection.
  return new Promise((resolve, reject) => {
    const area = document.createElement("textarea")
    area.value = text
    area.setAttribute("readonly", "")
    area.style.position = "fixed"
    area.style.opacity = "0"
    document.body.appendChild(area)
    area.select()
    let copied = false
    try {
      copied = document.execCommand("copy")
    } catch {
      copied = false
    }
    document.body.removeChild(area)
    copied ? resolve() : reject(new Error("copy is not available"))
  })
}

for (const button of document.querySelectorAll(".copy-button")) {
  button.addEventListener("click", async () => {
    const code = button.parentElement.querySelector("pre")
    if (!code) return
    try {
      await copyText(code.textContent)
    } catch {
      return
    }
    button.dataset.label ??= button.getAttribute("aria-label")
    button.setAttribute("aria-label", "Copied")
    button.classList.add("copy-button-copied")
    setTimeout(() => {
      button.classList.remove("copy-button-copied")
      button.setAttribute("aria-label", button.dataset.label)
    }, 2000)
  })
}

// Extend the static copyright range once the calendar moves past 2026.
const year = new Date().getFullYear()
if (year > 2026) {
  for (const el of document.querySelectorAll(".copyright")) {
    el.textContent = `© 2026–${year} Jacek Furmankiewicz`
  }
}
