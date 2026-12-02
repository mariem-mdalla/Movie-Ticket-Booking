document.addEventListener("DOMContentLoaded", () => {
    const form = document.getElementById("showtime-form");
    if (!form) return;

    const movie = document.getElementById("showtime-movie");
    const start = document.getElementById("showtime-start");
    const preview = document.getElementById("showtime-preview-text");
    const turnaroundMinutes = Number(form.dataset.turnaroundMinutes);
    const dateTimeFormat = new Intl.DateTimeFormat(undefined, {
        weekday: "short",
        day: "numeric",
        month: "short",
        hour: "2-digit",
        minute: "2-digit",
        hourCycle: "h23"
    });

    function updatePreview() {
        const duration = Number(movie.selectedOptions[0]?.dataset.duration);
        const parts = start.value.match(/^(\d{4})-(\d{2})-(\d{2})T(\d{2}):(\d{2})$/);
        if (!duration || !parts) {
            preview.textContent = "Choose a film and start time to see when it ends.";
            return;
        }

        const end = new Date(
            Number(parts[1]), Number(parts[2]) - 1, Number(parts[3]),
            Number(parts[4]), Number(parts[5])
        );
        if (Number.isNaN(end.getTime())) {
            preview.textContent = "Enter a valid start time to see when the film ends.";
            return;
        }
        end.setMinutes(end.getMinutes() + duration);
        const nextAvailable = new Date(end.getTime() + turnaroundMinutes * 60_000);
        preview.textContent = `Film ends ${dateTimeFormat.format(end)}. Earliest next start in this room: ${dateTimeFormat.format(nextAvailable)}.`;
    }

    movie.addEventListener("change", updatePreview);
    start.addEventListener("input", updatePreview);
    updatePreview();
});
