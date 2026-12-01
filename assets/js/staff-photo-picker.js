// Adds a gallery picker to each dynamically rendered employee report form.
const root = document.getElementById("staffTasks");
if (root) {
  const wired = new WeakSet();
  const wire = form => {
    if (wired.has(form)) return;
    wired.add(form);
    const controls = form.querySelector(".staff-photo-controls");
    const preview = form.querySelector("[data-photo-preview]");
    const status = form.querySelector("[data-photo-status]");
    if (!controls || !preview) return;
    const input = document.createElement("input");
    input.type = "file";
    input.accept = "image/*";
    input.multiple = true;
    input.hidden = true;
    input.setAttribute("aria-label", "Choose site photos from gallery");
    const button = document.createElement("button");
    button.type = "button";
    button.className = "staff-outline-button";
    button.textContent = "Choose from gallery";
    button.addEventListener("click", () => input.click());
    controls.append(button, input);
    input.addEventListener("change", () => {
      const files = Array.from(input.files || []);
      input.value = "";
      const selected = form.__selectedPhotos || (form.__selectedPhotos = []);
      for (const file of files) {
        if (!file.type.startsWith("image/")) { if (status) status.textContent = "Only image files can be attached."; continue; }
        if (file.size > 15 * 1024 * 1024) { if (status) status.textContent = "Each image must be smaller than 15 MB."; continue; }
        if (selected.length >= 10) { if (status) status.textContent = "Maximum 10 site photos reached."; break; }
        selected.push(file);
      }
      preview.replaceChildren();
      selected.forEach((file, index) => {
        const item = document.createElement("span");
        item.className = "staff-photo-thumb";
        const img = document.createElement("img");
        img.src = URL.createObjectURL(file);
        img.alt = "Site photo " + (index + 1);
        const remove = document.createElement("button");
        remove.type = "button";
        remove.className = "staff-outline-button";
        remove.textContent = "Remove";
        remove.addEventListener("click", () => {
          selected.splice(index, 1);
          input.dispatchEvent(new Event("change"));
        });
        const caption = document.createElement("small");
        caption.textContent = "Site photo " + (index + 1);
        item.append(img, caption, remove);
        preview.append(item);
      });
      if (status) status.textContent = selected.length + " photo(s) ready. GPS/location is not collected.";
    });
  };
  const scan = () => root.querySelectorAll("form[data-task-form]").forEach(wire);
  new MutationObserver(scan).observe(root, { childList: true, subtree: true });
  scan();
}
