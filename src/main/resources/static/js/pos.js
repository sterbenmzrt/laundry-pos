/* Mini Laundry POS - Lightweight Vanilla JS (Zero Dependencies)
 * Handles touch service tiles, quantity stepper, quick presets, live bill preview,
 * instant queue search, and demo login quick-fill.
 * Note: Final price calculation is always enforced server-side by OOP LaundryService.
 */

(function () {
    "use strict";

    const HANDLING_FEE_SATUAN = 2000;
    const EXPRESS_RATE = 0.5;
    const MIN_WEIGHT_KILOAN = 1.0;

    function formatRupiah(amount) {
        const rounded = Math.round(amount);
        return "Rp" + rounded.toLocaleString("id-ID");
    }

    function formatEstimateDate(hoursToAdd) {
        const target = new Date(Date.now() + hoursToAdd * 3600 * 1000);
        const pad = (n) => String(n).padStart(2, "0");
        return (
            pad(target.getDate()) +
            "-" +
            pad(target.getMonth() + 1) +
            "-" +
            target.getFullYear() +
            " " +
            pad(target.getHours()) +
            ":" +
            pad(target.getMinutes())
        );
    }

    function initCashierPos() {
        const tiles = Array.from(document.querySelectorAll(".service-tile"));
        const serviceIdInput = document.getElementById("serviceId");
        const qtyInput = document.getElementById("quantity");
        const qtyUnit = document.getElementById("qtyUnit");
        const expressInput = document.getElementById("expressInput");
        const presetContainer = document.getElementById("presetRow");
        const categoryTabs = Array.from(document.querySelectorAll(".category-tab"));
        const speedButtons = Array.from(document.querySelectorAll(".speed-btn"));
        const btnMinus = document.getElementById("qtyMinus");
        const btnPlus = document.getElementById("qtyPlus");

        if (!tiles.length || !serviceIdInput || !qtyInput || !expressInput) {
            return;
        }

        const elServiceName = document.getElementById("billServiceName");
        const elBaseRow = document.getElementById("billBase");
        const elHandlingRow = document.getElementById("billHandlingRow");
        const elHandlingVal = document.getElementById("billHandling");
        const elExpressRow = document.getElementById("billExpressRow");
        const elExpressVal = document.getElementById("billExpress");
        const elEstimate = document.getElementById("billEstimate");
        const elTotal = document.getElementById("billTotal");
        const elNotice = document.getElementById("posNotice");
        const elRegularHours = document.getElementById("regularHoursLabel");
        const elExpressHours = document.getElementById("expressHoursLabel");

        let selectedTile = null;

        function renderPresets(category) {
            if (!presetContainer) return;
            presetContainer.innerHTML = "";
            const isKiloan = category === "KILOAN";
            const unit = isKiloan ? "kg" : "pcs";
            const presets = [1, 2, 3, 5];

            presets.forEach((val) => {
                const btn = document.createElement("button");
                btn.type = "button";
                btn.className = "preset-chip";
                btn.textContent = val + " " + unit;
                btn.addEventListener("click", () => {
                    qtyInput.value = isKiloan ? val.toFixed(1) : String(val);
                    updateBillPreview();
                });
                presetContainer.appendChild(btn);
            });

            if (isKiloan) {
                const halfBtn = document.createElement("button");
                halfBtn.type = "button";
                halfBtn.className = "preset-chip";
                halfBtn.textContent = "+0,5 kg";
                halfBtn.addEventListener("click", () => {
                    const current = parseFloat(qtyInput.value) || 0;
                    qtyInput.value = (current + 0.5).toFixed(1);
                    updateBillPreview();
                });
                presetContainer.appendChild(halfBtn);
            }
        }

        function setNotice(text) {
            if (!elNotice) return;
            if (text) {
                elNotice.textContent = text;
                elNotice.classList.add("visible");
            } else {
                elNotice.textContent = "";
                elNotice.classList.remove("visible");
            }
        }

        function updateBillPreview() {
            if (!selectedTile) {
                if (elServiceName) elServiceName.textContent = "Pilih layanan";
                if (elBaseRow) elBaseRow.textContent = "Rp0";
                if (elTotal) elTotal.textContent = "Rp0";
                if (elEstimate) elEstimate.textContent = "-";
                if (elHandlingRow) elHandlingRow.classList.add("hidden");
                if (elExpressRow) elExpressRow.classList.add("hidden");
                setNotice("");
                return;
            }

            const name = selectedTile.dataset.name;
            const category = selectedTile.dataset.category;
            const basePrice = parseFloat(selectedTile.dataset.price) || 0;
            const hours = parseInt(selectedTile.dataset.hours, 10) || 24;
            const isExpress = expressInput.value === "true";

            let qty = parseFloat(qtyInput.value);
            if (isNaN(qty) || qty <= 0) {
                qty = 0;
            }

            const isKiloan = category === "KILOAN";
            const expressHours = Math.max(1, Math.floor(hours / 2));

            if (elServiceName) elServiceName.textContent = name;
            if (elRegularHours) elRegularHours.textContent = hours + " jam";
            if (elExpressHours) elExpressHours.textContent = expressHours + " jam";

            let baseTotal = 0;
            let handlingTotal = 0;
            let notice = "";

            if (qty > 0) {
                if (isKiloan) {
                    const billableQty = Math.max(qty, MIN_WEIGHT_KILOAN);
                    baseTotal = basePrice * billableQty;
                    if (qty < MIN_WEIGHT_KILOAN) {
                        notice = "Berat di bawah 1,0 kg dihitung minimum 1,0 kg.";
                    }
                    if (elHandlingRow) elHandlingRow.classList.add("hidden");
                } else {
                    const intQty = Math.round(qty);
                    if (qty !== intQty) {
                        notice = "Layanan SATUAN wajib bilangan bulat (akan dibulatkan).";
                    }
                    baseTotal = basePrice * qty;
                    handlingTotal = HANDLING_FEE_SATUAN * qty;
                    if (elHandlingRow) elHandlingRow.classList.remove("hidden");
                    if (elHandlingVal) elHandlingVal.textContent = formatRupiah(handlingTotal);
                }
            } else {
                if (elHandlingRow) elHandlingRow.classList.add("hidden");
            }

            const regularSubtotal = baseTotal + handlingTotal;
            const expressSurcharge = isExpress ? regularSubtotal * EXPRESS_RATE : 0;
            const finalTotal = regularSubtotal + expressSurcharge;

            if (elBaseRow) elBaseRow.textContent = formatRupiah(baseTotal);
            if (elExpressRow) {
                elExpressRow.classList.toggle("hidden", !isExpress);
            }
            if (elExpressVal) elExpressVal.textContent = formatRupiah(expressSurcharge);
            if (elTotal) elTotal.textContent = formatRupiah(finalTotal);
            if (elEstimate) {
                elEstimate.textContent = formatEstimateDate(isExpress ? expressHours : hours);
            }
            setNotice(notice);
        }

        function selectTile(tile) {
            tiles.forEach((t) => t.classList.remove("selected"));
            tile.classList.add("selected");
            selectedTile = tile;
            serviceIdInput.value = tile.dataset.id;

            const isKiloan = tile.dataset.category === "KILOAN";
            if (qtyUnit) qtyUnit.textContent = isKiloan ? "kg" : "pcs";
            qtyInput.step = isKiloan ? "0.5" : "1";
            qtyInput.min = isKiloan ? "0.1" : "1";

            let currentQty = parseFloat(qtyInput.value);
            if (isNaN(currentQty) || currentQty <= 0) {
                qtyInput.value = isKiloan ? "1.0" : "1";
            } else if (!isKiloan && Math.floor(currentQty) !== currentQty) {
                qtyInput.value = String(Math.max(1, Math.round(currentQty)));
            }

            renderPresets(tile.dataset.category);
            updateBillPreview();
        }

        function setExpress(isExpress) {
            expressInput.value = isExpress ? "true" : "false";
            speedButtons.forEach((btn) => {
                btn.classList.toggle("active", (btn.dataset.express === "true") === isExpress);
            });
            updateBillPreview();
        }

        // Bind service tiles
        tiles.forEach((tile) => {
            tile.addEventListener("click", () => selectTile(tile));
        });

        // Bind category filter tabs
        categoryTabs.forEach((tab) => {
            tab.addEventListener("click", () => {
                const filter = tab.dataset.filter;
                categoryTabs.forEach((t) => t.classList.remove("active"));
                tab.classList.add("active");
                tiles.forEach((tile) => {
                    const match = filter === "ALL" || tile.dataset.category === filter;
                    tile.classList.toggle("hidden", !match);
                });
            });
        });

        // Bind stepper buttons
        if (btnMinus) {
            btnMinus.addEventListener("click", () => {
                const isKiloan = selectedTile && selectedTile.dataset.category === "KILOAN";
                const step = isKiloan ? 0.5 : 1;
                const min = isKiloan ? 0.5 : 1;
                const next = Math.max(min, (parseFloat(qtyInput.value) || min) - step);
                qtyInput.value = isKiloan ? next.toFixed(1) : String(Math.round(next));
                updateBillPreview();
            });
        }

        if (btnPlus) {
            btnPlus.addEventListener("click", () => {
                const isKiloan = selectedTile && selectedTile.dataset.category === "KILOAN";
                const step = isKiloan ? 0.5 : 1;
                const next = (parseFloat(qtyInput.value) || 0) + step;
                qtyInput.value = isKiloan ? next.toFixed(1) : String(Math.round(next));
                updateBillPreview();
            });
        }

        qtyInput.addEventListener("input", updateBillPreview);

        // Bind speed toggle buttons
        speedButtons.forEach((btn) => {
            btn.addEventListener("click", () => {
                setExpress(btn.dataset.express === "true");
            });
        });

        // Initial selection: restore server value or pick first active service
        const existingId = serviceIdInput.value;
        const initialTile =
            tiles.find((t) => t.dataset.id === existingId) || tiles[0];
        if (initialTile) {
            selectTile(initialTile);
        }
        setExpress(expressInput.value === "true");
    }

    function initOrderSearch() {
        const searchInput = document.getElementById("orderSearch");
        if (!searchInput) return;

        const searchableItems = Array.from(document.querySelectorAll("[data-search]"));
        searchInput.addEventListener("input", () => {
            const term = searchInput.value.trim().toLowerCase();
            searchableItems.forEach((el) => {
                const haystack = (el.dataset.search || "").toLowerCase();
                el.style.display = !term || haystack.includes(term) ? "" : "none";
            });
        });
    }

    function initLoginQuickFill() {
        const quickButtons = Array.from(document.querySelectorAll("[data-fill-user]"));
        const userField = document.getElementById("username");
        const passField = document.getElementById("password");
        if (!quickButtons.length || !userField || !passField) return;

        quickButtons.forEach((btn) => {
            btn.addEventListener("click", () => {
                userField.value = btn.dataset.fillUser || "";
                passField.value = btn.dataset.fillPass || "";
                userField.focus();
            });
        });
    }

    document.addEventListener("DOMContentLoaded", () => {
        initCashierPos();
        initOrderSearch();
        initLoginQuickFill();
    });
})();
