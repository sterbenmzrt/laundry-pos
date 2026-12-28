/* Mini Laundry POS - Raptor Fast Cashier Live Preview (Vanilla JS, Zero Dependencies)
 * Visual preview only: authoritative price & estimate calculation always runs server-side
 * in Java OOP classes (KiloanService / SatuanService) when the form posts to /orders/new.
 */

(function () {
    "use strict";

    const HANDLING_FEE_SATUAN = 2000;
    const EXPRESS_RATE = 0.5;
    const MIN_WEIGHT_KILOAN = 1.0;

    function formatRupiah(amount) {
        const rounded = Math.round(amount);
        return "Rp " + rounded.toLocaleString("id-ID");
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

    function initCashierScreen() {
        const tiles = Array.from(document.querySelectorAll(".service-tile"));
        const qtyInput = document.getElementById("quantity");
        if (!tiles.length || !qtyInput) return;

        const customerInput = document.getElementById("customerName");
        const clearCustomerBtn = document.getElementById("clearCustomerBtn");
        const categoryPills = Array.from(document.querySelectorAll(".category-pill"));
        const speedCards = Array.from(document.querySelectorAll(".speed-card"));
        const presetChips = Array.from(document.querySelectorAll(".preset-chip"));
        const btnMinus = document.getElementById("qtyMinus");
        const btnPlus = document.getElementById("qtyPlus");
        const qtyUnit = document.getElementById("qtyUnit");

        const elServiceName = document.getElementById("summaryServiceName");
        const elCategoryBadge = document.getElementById("summaryCategoryBadge");
        const elQty = document.getElementById("summaryQty");
        const elSpeed = document.getElementById("summarySpeed");
        const elBase = document.getElementById("summaryBase");
        const elHandlingRow = document.getElementById("summaryHandlingRow");
        const elHandling = document.getElementById("summaryHandling");
        const elExpressRow = document.getElementById("summaryExpressRow");
        const elExpress = document.getElementById("summaryExpress");
        const elEstimate = document.getElementById("summaryEstimate");
        const elTotal = document.getElementById("summaryTotal");
        const elStickyTotal = document.getElementById("mobileStickyTotal");
        const elRegularHours = document.getElementById("regularHoursLabel");
        const elExpressHours = document.getElementById("expressHoursLabel");
        const elNotice = document.getElementById("posNotice");

        function getSelectedTile() {
            return tiles.find((tile) => {
                const radio = tile.querySelector(".service-radio");
                return radio && radio.checked;
            }) || null;
        }

        function isExpressSelected() {
            const expressRadio = document.querySelector(".speed-radio[value='true']");
            return Boolean(expressRadio && expressRadio.checked);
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

        function syncClearButton() {
            if (!customerInput || !clearCustomerBtn) return;
            clearCustomerBtn.classList.toggle("visible", customerInput.value.length > 0);
        }

        function syncPresetActiveState(qtyVal, isKiloan) {
            presetChips.forEach((chip) => {
                const preset = parseFloat(chip.dataset.preset);
                chip.textContent = preset + (isKiloan ? " kg" : " pcs");
                chip.classList.toggle("active", !isNaN(qtyVal) && Math.abs(qtyVal - preset) < 0.001);
            });
        }

        function syncSpeedVisuals() {
            const express = isExpressSelected();
            speedCards.forEach((card) => {
                const isCardExpress = card.dataset.speedCard === "true";
                card.classList.toggle("active", isCardExpress === express);
            });
        }

        function syncTileVisuals() {
            tiles.forEach((tile) => {
                const radio = tile.querySelector(".service-radio");
                tile.classList.toggle("active", Boolean(radio && radio.checked));
            });
        }

        function updateSummary() {
            syncTileVisuals();
            syncSpeedVisuals();

            const activeTile = getSelectedTile();
            const isExpress = isExpressSelected();

            if (!activeTile) {
                if (elServiceName) elServiceName.textContent = "Pilih layanan";
                if (elCategoryBadge) elCategoryBadge.classList.add("hidden");
                if (elQty) elQty.textContent = "-";
                if (elSpeed) elSpeed.textContent = isExpress ? "Ekspres (+50%)" : "Reguler";
                if (elBase) elBase.textContent = "Rp 0";
                if (elHandlingRow) elHandlingRow.classList.add("hidden");
                if (elExpressRow) elExpressRow.classList.add("hidden");
                if (elEstimate) elEstimate.textContent = "-";
                if (elTotal) elTotal.textContent = "Rp 0";
                if (elStickyTotal) elStickyTotal.textContent = "Rp 0";
                setNotice("");
                return;
            }

            const name = activeTile.dataset.name || "";
            const category = activeTile.dataset.category || "KILOAN";
            const basePrice = parseFloat(activeTile.dataset.price) || 0;
            const regularHours = parseInt(activeTile.dataset.hours, 10) || 24;
            const isKiloan = category === "KILOAN";
            const unit = isKiloan ? "kg" : "pcs";
            const expressHours = Math.max(1, Math.floor(regularHours / 2));

            qtyInput.step = isKiloan ? "0.5" : "1";
            qtyInput.min = isKiloan ? "0.1" : "1";
            if (qtyUnit) qtyUnit.textContent = unit;
            if (elRegularHours) elRegularHours.textContent = "Normal (" + regularHours + " jam)";
            if (elExpressHours) elExpressHours.textContent = "Cepat (" + expressHours + " jam)";

            let qty = parseFloat(qtyInput.value);
            if (isNaN(qty) || qty <= 0) {
                qty = 0;
            }

            syncPresetActiveState(qty, isKiloan);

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
                    if (Math.floor(qty) !== qty) {
                        notice = "Layanan SATUAN wajib bilangan bulat (tanpa desimal).";
                    }
                    baseTotal = basePrice * qty;
                    handlingTotal = HANDLING_FEE_SATUAN * qty;
                    if (elHandlingRow) elHandlingRow.classList.remove("hidden");
                    if (elHandling) elHandling.textContent = formatRupiah(handlingTotal);
                }
            } else {
                if (elHandlingRow) elHandlingRow.classList.add("hidden");
            }

            const regularSubtotal = baseTotal + handlingTotal;
            const expressSurcharge = isExpress ? regularSubtotal * EXPRESS_RATE : 0;
            const finalTotal = regularSubtotal + expressSurcharge;
            const formattedTotal = formatRupiah(finalTotal);

            if (elServiceName) elServiceName.textContent = name;
            if (elCategoryBadge) {
                elCategoryBadge.textContent = category;
                elCategoryBadge.classList.remove("hidden");
            }
            if (elQty) {
                elQty.textContent = (qty > 0 ? (isKiloan ? qty.toFixed(1) : String(qty)) : "0") + " " + unit;
            }
            if (elSpeed) {
                elSpeed.textContent = isExpress ? "Ekspres (+50%)" : "Reguler";
            }
            if (elBase) elBase.textContent = formatRupiah(baseTotal);
            if (elExpressRow) elExpressRow.classList.toggle("hidden", !isExpress);
            if (elExpress) elExpress.textContent = formatRupiah(expressSurcharge);
            if (elEstimate) {
                elEstimate.textContent = formatEstimateDate(isExpress ? expressHours : regularHours);
            }
            if (elTotal) elTotal.textContent = formattedTotal;
            if (elStickyTotal) elStickyTotal.textContent = formattedTotal;
            setNotice(notice);
        }

        // Customer quick-clear button
        if (customerInput && clearCustomerBtn) {
            customerInput.addEventListener("input", syncClearButton);
            clearCustomerBtn.addEventListener("click", () => {
                customerInput.value = "";
                syncClearButton();
                customerInput.focus();
            });
            syncClearButton();
        }

        // Category filter pills
        categoryPills.forEach((pill) => {
            pill.addEventListener("click", () => {
                const filter = pill.dataset.filter;
                categoryPills.forEach((p) => p.classList.remove("active"));
                pill.classList.add("active");
                tiles.forEach((tile) => {
                    const visible = filter === "ALL" || tile.dataset.category === filter;
                    tile.classList.toggle("hidden", !visible);
                });
            });
        });

        // Service tile radio changes
        tiles.forEach((tile) => {
            const radio = tile.querySelector(".service-radio");
            if (!radio) return;
            radio.addEventListener("change", () => {
                const isKiloan = tile.dataset.category === "KILOAN";
                const current = parseFloat(qtyInput.value);
                if (isNaN(current) || current <= 0) {
                    qtyInput.value = isKiloan ? "1.0" : "1";
                } else if (!isKiloan && Math.floor(current) !== current) {
                    qtyInput.value = String(Math.max(1, Math.round(current)));
                }
                updateSummary();
            });
        });

        // Stepper - / +
        if (btnMinus) {
            btnMinus.addEventListener("click", () => {
                const active = getSelectedTile();
                const isKiloan = !active || active.dataset.category === "KILOAN";
                const step = isKiloan ? 0.5 : 1;
                const min = isKiloan ? 0.5 : 1;
                const current = parseFloat(qtyInput.value) || min;
                const next = Math.max(min, current - step);
                qtyInput.value = isKiloan ? next.toFixed(1) : String(Math.round(next));
                updateSummary();
            });
        }

        if (btnPlus) {
            btnPlus.addEventListener("click", () => {
                const active = getSelectedTile();
                const isKiloan = !active || active.dataset.category === "KILOAN";
                const step = isKiloan ? 0.5 : 1;
                const current = parseFloat(qtyInput.value) || 0;
                const next = current + step;
                qtyInput.value = isKiloan ? next.toFixed(1) : String(Math.round(next));
                updateSummary();
            });
        }

        // Quick preset chips (1, 2, 3, 5, 10)
        presetChips.forEach((chip) => {
            chip.addEventListener("click", () => {
                const active = getSelectedTile();
                const isKiloan = !active || active.dataset.category === "KILOAN";
                const presetVal = parseFloat(chip.dataset.preset) || 1;
                qtyInput.value = isKiloan ? presetVal.toFixed(1) : String(Math.round(presetVal));
                updateSummary();
            });
        });

        // Direct typing in quantity
        qtyInput.addEventListener("input", updateSummary);

        // Speed toggle radios
        speedCards.forEach((card) => {
            const radio = card.querySelector(".speed-radio");
            if (radio) {
                radio.addEventListener("change", updateSummary);
            }
        });

        // Initialize default tile & quantity if none selected on initial GET
        if (!getSelectedTile() && tiles.length > 0) {
            const firstRadio = tiles[0].querySelector(".service-radio");
            if (firstRadio) {
                firstRadio.checked = true;
            }
        }
        const initialTile = getSelectedTile();
        if (initialTile && (!qtyInput.value || parseFloat(qtyInput.value) <= 0)) {
            const isKiloan = initialTile.dataset.category === "KILOAN";
            qtyInput.value = isKiloan ? "1.0" : "1";
        }

        updateSummary();
    }

    document.addEventListener("DOMContentLoaded", initCashierScreen);
})();
