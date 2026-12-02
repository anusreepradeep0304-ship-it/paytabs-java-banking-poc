document.addEventListener("DOMContentLoaded", function () {

    const searchInput = document.getElementById("transactionSearch");
    const statusFilter = document.getElementById("statusFilter");
    const typeFilter = document.getElementById("typeFilter");
    const table = document.getElementById("transactionTable");

    // Search and filter transaction records

    function filterTransactions() {

        if (!table) return;

        const searchText = searchInput
            ? searchInput.value.toLowerCase().trim()
            : "";

        const selectedStatus = statusFilter
            ? statusFilter.value
            : "all";

        const selectedType = typeFilter
            ? typeFilter.value
            : "all";

        const rows = table.querySelectorAll("tbody tr");

        let visibleCount = 0;

        rows.forEach(function (row) {

            if (row.querySelector(".empty-state")) return;
            if (row.id === "noMatchingResults") return;

            const rowText = row.textContent.toLowerCase();

            const matchesSearch =
                rowText.includes(searchText);

            const matchesStatus =
                selectedStatus === "all" ||
                row.dataset.status === selectedStatus;

            const matchesType =
                selectedType === "all" ||
                row.dataset.type === selectedType;

            const visible =
                matchesSearch &&
                matchesStatus &&
                matchesType;

            row.style.display = visible ? "" : "none";

            if (visible) visibleCount++;

        });

        let emptyRow =
            document.getElementById("noMatchingResults");

        const hasRecords = Array.from(rows).some(row =>
            !row.querySelector(".empty-state") &&
            row.id !== "noMatchingResults"
        );

        if (!emptyRow && hasRecords) {

            emptyRow = document.createElement("tr");
            emptyRow.id = "noMatchingResults";

            const cell = document.createElement("td");

            cell.colSpan =
                table.querySelectorAll("thead th").length;

            cell.className = "empty-state";
            cell.textContent = "No matching transactions found.";

            emptyRow.appendChild(cell);
            table.querySelector("tbody").appendChild(emptyRow);
        }

        if (emptyRow) {
            emptyRow.style.display =
                visibleCount === 0 ? "" : "none";
        }
    }

    if (searchInput) {
        searchInput.addEventListener("input", filterTransactions);
    }

    if (statusFilter) {
        statusFilter.addEventListener("change", filterTransactions);
    }

    if (typeFilter) {
        typeFilter.addEventListener("change", filterTransactions);
    }

    // Convert timestamps into readable local date and time

    document.querySelectorAll(".transaction-date")
        .forEach(function (element) {

            const rawDate = element.textContent.trim();
            const date = new Date(rawDate);

            if (!Number.isNaN(date.getTime())) {

                element.textContent = date.toLocaleString(
                    "en-IN",
                    {
                        day: "2-digit",
                        month: "short",
                        year: "numeric",
                        hour: "2-digit",
                        minute: "2-digit",
                        hour12: true
                    }
                );
            }
        });

    // Highlight selected sidebar navigation

    const navLinks = document.querySelectorAll(".nav-link");

    navLinks.forEach(function (link) {

        link.addEventListener("click", function () {

            navLinks.forEach(function (item) {
                item.classList.remove("active");
            });

            link.classList.add("active");
        });
    });

    // Prevent accidental duplicate transaction submissions

    const transactionForm = document.querySelector(
        'form[action="/customer/transaction"]'
    );

    if (transactionForm) {

        transactionForm.addEventListener("submit", function () {

            const button = transactionForm.querySelector(
                'button[type="submit"]'
            );

            if (button) {
                button.disabled = true;
                button.textContent = "Processing...";
                button.style.opacity = "0.7";
            }
        });
    }

    // Display a neutral chart when no transactions exist

    const donut = document.querySelector(".donut-chart");

    if (donut && document.querySelector(".chart-note")) {
        donut.style.background = "#e2e8f0";
    }

});