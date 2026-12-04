const gallery = document.getElementById("gallery");
const countLabel = document.getElementById("count");
const form = document.getElementById("workout-form");
const message = document.getElementById("message");
const workouts = new Map();

function showMessage(text, ok) {
    message.textContent = text;
    message.className = ok ? "ok" : "error";
}

function createCard(workout) {
    const card = document.createElement("article");
    card.className = "card";
    const available = workout.seatsAvailable > 0;
    card.innerHTML =
        `<img alt="Обкладинка" src="${escapeHtml(workout.coverUrl)}">` +
        `<div class="info">` +
        `<p class="title">${escapeHtml(workout.title)}</p>` +
        `<p class="trainer">${escapeHtml(workout.trainer)}</p>` +
        `<p class="meta">${workout.durationMin} хв</p>` +
        `<span class="badge ${available ? "" : "none"}">` +
        (available ? `Вільних місць: ${workout.seatsAvailable}` : "Місць немає") +
        `</span></div>`;
    return card;
}

function escapeHtml(value) {
    return String(value).replace(/[&<>"']/g, ch =>
        ({ "&": "&amp;", "<": "&lt;", ">": "&gt;", '"': "&quot;", "'": "&#39;" }[ch]));
}

function renderWorkouts() {
    gallery.replaceChildren();
    for (const workout of workouts.values()) {
        gallery.appendChild(createCard(workout));
    }
    countLabel.textContent = "(" + workouts.size + ")";
}

async function loadWorkouts() {
    const response = await fetch("/workouts", { cache: "no-store" });
    if (!response.ok) {
        throw new Error("HTTP " + response.status);
    }
    const list = await response.json();
    workouts.clear();
    for (const workout of list) {
        workouts.set(workout.id, workout);
    }
    renderWorkouts();
}

form.addEventListener("submit", async event => {
    event.preventDefault();
    const data = new FormData(form);
    const draft = {
        title: data.get("title"),
        trainer: data.get("trainer"),
        durationMin: Number(data.get("duration")),
        seatsAvailable: Number(data.get("seats")),
        coverUrl: data.get("cover")
    };
    try {
        const response = await fetch("/workouts", {
            method: "POST",
            headers: { "Content-Type": "application/json" },
            body: JSON.stringify(draft)
        });
        if (!response.ok) {
            const error = await response.json().catch(() => ({}));
            throw new Error(error.message || "Помилка " + response.status);
        }
        const workout = await response.json();
        workouts.set(workout.id, workout);
        renderWorkouts();
        form.reset();
        showMessage("Заняття «" + workout.title + "» збережено", true);
    } catch (e) {
        showMessage("Не вдалося зберегти: " + e.message, false);
    }
});

loadWorkouts().catch(e => showMessage("Не вдалося завантажити розклад: " + e.message, false));
