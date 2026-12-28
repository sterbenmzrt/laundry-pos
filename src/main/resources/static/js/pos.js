/* Mini Laundry POS - Shared Lightweight Vanilla JS (Zero Dependencies)
 * Handles instant order queue search across both desktop table and mobile cards.
 */

(function () {
    "use strict";

    function initOrderSearch() {
        const searchInput = document.getElementById("orderSearch");
        if (!searchInput) return;

        const tableRows = Array.from(document.querySelectorAll("tbody tr[data-search]"));
        const orderCards = Array.from(document.querySelectorAll(".order-card[data-search]"));
        const emptyRow = document.getElementById("searchEmptyRow");
        const emptyCard = document.getElementById("searchEmptyCard");

        searchInput.addEventListener("input", () => {
            const term = searchInput.value.trim().toLowerCase();

            let visibleRows = 0;
            tableRows.forEach((row) => {
                const haystack = (row.dataset.search || "").toLowerCase();
                const match = !term || haystack.includes(term);
                row.style.display = match ? "" : "none";
                if (match) visibleRows += 1;
            });
            if (emptyRow) {
                emptyRow.style.display = visibleRows === 0 && tableRows.length > 0 ? "" : "none";
            }

            let visibleCards = 0;
            orderCards.forEach((card) => {
                const haystack = (card.dataset.search || "").toLowerCase();
                const match = !term || haystack.includes(term);
                card.style.display = match ? "" : "none";
                if (match) visibleCards += 1;
            });
            if (emptyCard) {
                emptyCard.style.display = visibleCards === 0 && orderCards.length > 0 ? "" : "none";
            }
        });
    }

    document.addEventListener("DOMContentLoaded", initOrderSearch);
})();
