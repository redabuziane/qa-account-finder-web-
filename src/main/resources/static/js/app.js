let selectedAccount = null;
let searchResults = [];

/* =====================================================
   REQUIRED SERVICE COMBINATION SELECTOR
   ===================================================== */

   let selectedPrimaryService = "";
   let selectedServiceMode = "";
   let selectedServiceAddons = new Set();

   
/* =====================================================
   CUSTOM BRAND DROPDOWN
   ===================================================== */

   function toggleBrandDropdown() {

    const dropdown =
        document.getElementById(
            "brandDropdown"
        );

    const trigger =
        document.getElementById(
            "brandDropdownTrigger"
        );

    if (!dropdown || !trigger) {
        return;
    }

    const isOpen =
        dropdown.classList.toggle(
            "open"
        );

    trigger.setAttribute(
        "aria-expanded",
        String(isOpen)
    );
}


function closeBrandDropdown() {

    const dropdown =
        document.getElementById(
            "brandDropdown"
        );

    const trigger =
        document.getElementById(
            "brandDropdownTrigger"
        );

    if (dropdown) {
        dropdown.classList.remove(
            "open"
        );
    }

    if (trigger) {
        trigger.setAttribute(
            "aria-expanded",
            "false"
        );
    }
}


function selectBrandOption(option) {

    if (!option) {
        return;
    }

    const value =
        option.dataset.value || "";

    const label =
        option.dataset.label || "ALL";

        const icon =
        option.dataset.icon || "";
    
    const logo =
        option.dataset.logo || "";

    const brandInput =
        document.getElementById(
            "brand"
        );

    const selectedText =
        document.getElementById(
            "brandSelectedText"
        );

    const selectedIcon =
        document.getElementById(
            "brandSelectedIcon"
        );


    if (brandInput) {
        brandInput.value = value;
    }

    if (selectedText) {
        selectedText.textContent = label;
    }

    const selectedIconContainer =
    document.getElementById(
        "brandSelectedIconContainer"
    );

if (selectedIconContainer) {

    if (logo) {

        selectedIconContainer.innerHTML = `
            <img
                src="${logo}"
                alt=""
                aria-hidden="true"
                class="brand-selected-logo">
        `;

    } else {

        selectedIconContainer.innerHTML = `
            <i
                id="brandSelectedIcon"
                class="fa-solid ${icon || "fa-tower-broadcast"}">
            </i>
        `;
    }
}


    document
        .querySelectorAll(
            "#brandDropdownMenu .brand-dropdown-option"
        )
        .forEach(item => {

            const selected =
                item === option;

            item.classList.toggle(
                "selected",
                selected
            );

            item.setAttribute(
                "aria-selected",
                String(selected)
            );
        });


    closeBrandDropdown();
}


function resetBrandDropdown() {

    const brandInput =
        document.getElementById(
            "brand"
        );

    const selectedText =
        document.getElementById(
            "brandSelectedText"
        );

    const selectedIcon =
        document.getElementById(
            "brandSelectedIcon"
        );

    const options =
        document.querySelectorAll(
            "#brandDropdownMenu .brand-dropdown-option"
        );


    if (brandInput) {
        brandInput.value = "";
    }

    if (selectedText) {
        selectedText.textContent = "ALL";
    }

    const selectedIconContainer =
    document.getElementById(
        "brandSelectedIconContainer"
    );

if (selectedIconContainer) {

    selectedIconContainer.innerHTML = `
        <i
            id="brandSelectedIcon"
            class="fa-solid fa-tower-broadcast">
        </i>
    `;
}


    options.forEach(option => {

        const selected =
            option.dataset.value === "";

        option.classList.toggle(
            "selected",
            selected
        );

        option.setAttribute(
            "aria-selected",
            String(selected)
        );
    });


    closeBrandDropdown();
}
/* =====================================================
   REUSABLE OPTIONAL-REQUIREMENT DROPDOWNS
   ===================================================== */

   function toggleQaDropdown(dropdownId) {

    const dropdown =
        document.getElementById(dropdownId);

    if (!dropdown) {
        return;
    }

    const wasOpen =
        dropdown.classList.contains("open");

    closeAllQaDropdowns();

    /* Also close Brand when another dropdown opens */
    closeBrandDropdown();

    if (!wasOpen) {

        dropdown.classList.add("open");

        const trigger =
            dropdown.querySelector(
                ".qa-dropdown-trigger"
            );

        if (trigger) {
            trigger.setAttribute(
                "aria-expanded",
                "true"
            );
        }
    }
}


function closeAllQaDropdowns() {

    document
        .querySelectorAll(".qa-dropdown")
        .forEach(dropdown => {

            dropdown.classList.remove("open");

            const trigger =
                dropdown.querySelector(
                    ".qa-dropdown-trigger"
                );

            if (trigger) {
                trigger.setAttribute(
                    "aria-expanded",
                    "false"
                );
            }
        });
}


function selectQaDropdownOption(option) {

    if (!option) {
        return;
    }

    const dropdown =
        option.closest(".qa-dropdown");

    if (!dropdown) {
        return;
    }

    const targetId =
        option.dataset.target;

    const value =
        option.dataset.value || "";

    const label =
        option.dataset.label || "ALL";

    const icon =
        option.dataset.icon || "fa-layer-group";

    const hiddenInput =
        document.getElementById(targetId);

    if (hiddenInput) {
        hiddenInput.value = value;
    }

    const selectedText =
        dropdown.querySelector(
            ".qa-selected-text"
        );

    if (selectedText) {
        selectedText.textContent = label;
    }

    const triggerIcon =
        dropdown.querySelector(
            ".qa-trigger-icon"
        );

    if (triggerIcon) {
        triggerIcon.innerHTML = `
            <i class="fa-solid ${icon}"></i>
        `;
    }

    dropdown
        .querySelectorAll(
            ".qa-dropdown-option"
        )
        .forEach(item => {

            const selected =
                item === option;

            item.classList.toggle(
                "selected",
                selected
            );

            item.setAttribute(
                "aria-selected",
                String(selected)
            );
        });

    closeAllQaDropdowns();
}


function resetQaDropdowns() {

    document
        .querySelectorAll(".qa-dropdown")
        .forEach(dropdown => {

            const allOption =
                dropdown.querySelector(
                    '.qa-dropdown-option[data-value=""]'
                );

            if (allOption) {
                selectQaDropdownOption(allOption);
            }
        });
}

/* =====================================================
   REQUIRED SERVICE SELECTOR
   ===================================================== */

   function selectPrimaryService(primaryService) {

    const normalizedPrimary =
        String(primaryService || "")
            .toUpperCase();

    const isClosing =
        selectedPrimaryService
        === normalizedPrimary;


    closeAllServicePanels();


    if (isClosing) {

        selectedPrimaryService = "";
        selectedServiceMode = "";
        selectedServiceAddons.clear();

        clearServiceSearchValues();
        updateServiceSelectorUI();
        updateServiceSelectionSummary();

        return;
    }


    selectedPrimaryService =
        normalizedPrimary;

    selectedServiceMode = "";
    selectedServiceAddons.clear();

    const panelId =
        normalizedPrimary === "INTERNET"
            ? "internetServicePanel"
            : "mobilityServicePanel";

    const panel =
        document.getElementById(panelId);

    if (panel) {

        panel.classList.add("open");

        panel.setAttribute(
            "aria-hidden",
            "false"
        );
    }


    updateServiceSelectorUI();
    syncRequiredServiceValues();
    updateServiceSelectionSummary();
}


function closeAllServicePanels() {

    document
        .querySelectorAll(
            ".service-config-panel"
        )
        .forEach(panel => {

            panel.classList.remove("open");

            panel.setAttribute(
                "aria-hidden",
                "true"
            );
        });


    document
        .querySelectorAll(
            ".service-primary-card"
        )
        .forEach(card => {

            card.setAttribute(
                "aria-expanded",
                "false"
            );
        });
}


function selectServiceMode(option) {

    if (!option) {
        return;
    }

    const primary =
        option.dataset.primary || "";

    const mode =
        option.dataset.mode || "";

    selectedPrimaryService = primary;
    selectedServiceMode = mode;

    selectedServiceAddons.clear();


    document
        .querySelectorAll(
            ".service-mode-option"
        )
        .forEach(item => {

            item.classList.toggle(
                "selected",
                item === option
            );
        });


    document
        .querySelectorAll(
            ".service-addon-option"
        )
        .forEach(item => {

            item.classList.remove(
                "selected"
            );
        });


    const internetAddons =
        document.getElementById(
            "internetAddons"
        );

    const mobilityAddons =
        document.getElementById(
            "mobilityAddons"
        );


    const showInternetAddons =
        mode === "INTERNET_OTHER";

    const showMobilityAddons =
        mode === "MOBILITY_OTHER";


    setAddonsVisibility(
        internetAddons,
        showInternetAddons
    );

    setAddonsVisibility(
        mobilityAddons,
        showMobilityAddons
    );


    syncRequiredServiceValues();
    updateServiceSelectorUI();
    updateServiceSelectionSummary();
}

function isServiceSelectionValid() {
    if (!selectedServiceMode) {
        return false;
    }

    const requiresAddon =
        selectedServiceMode === "INTERNET_OTHER"
        || selectedServiceMode === "MOBILITY_OTHER";

    return !requiresAddon || selectedServiceAddons.size > 0;
}


function updateServiceConfirmButtons() {
    const canConfirm = isServiceSelectionValid();

    document
        .querySelectorAll(".service-confirm-button")
        .forEach(button => {
            button.disabled = !canConfirm;
        });
}


function confirmServiceRequirements() {
    if (!isServiceSelectionValid()) {
        return;
    }

    const primaryButtonId =
        selectedPrimaryService === "INTERNET"
            ? "internetServiceButton"
            : "mobilityServiceButton";

    closeAllServicePanels();

    const primaryButton =
        document.getElementById(primaryButtonId);

    if (primaryButton) {
        primaryButton.focus();
    }
}


function setAddonsVisibility(
    element,
    visible
) {

    if (!element) {
        return;
    }

    element.classList.toggle(
        "visible",
        visible
    );

    element.setAttribute(
        "aria-hidden",
        String(!visible)
    );
}


function toggleServiceAddon(option) {

    if (!option) {
        return;
    }

    const service =
        option.dataset.service || "";

    if (!service) {
        return;
    }


    if (
        selectedServiceAddons.has(
            service
        )
    ) {

        selectedServiceAddons.delete(
            service
        );

        option.classList.remove(
            "selected"
        );

    } else {

        selectedServiceAddons.add(
            service
        );

        option.classList.add(
            "selected"
        );
    }


    syncRequiredServiceValues();
    updateServiceSelectionSummary();
}


function getConfiguredServices() {

    const services = new Set();


    if (
        selectedPrimaryService
        === "INTERNET"
    ) {

        services.add("INTERNET");


        if (
            selectedServiceMode
            === "INTERNET_MOBILITY"
        ) {
            services.add("MOBILITY");
        }


        if (
            selectedServiceMode
            === "INTERNET_OTHER"
        ) {

            selectedServiceAddons
                .forEach(service => {

                    services.add(service);
                });
        }
    }


    if (
        selectedPrimaryService
        === "MOBILITY"
    ) {

        services.add("MOBILITY");


        if (
            selectedServiceMode
            === "MOBILITY_OTHER"
        ) {

            selectedServiceAddons
                .forEach(service => {

                    services.add(service);
                });
        }
    }


    return Array.from(services);
}


function syncRequiredServiceValues() {

    const selectedServices =
        new Set(
            getConfiguredServices()
        );


    document
        .querySelectorAll(
            ".service-search-values " +
            'input[type="checkbox"]'
        )
        .forEach(input => {

            input.checked =
                selectedServices.has(
                    input.value
                );
        });
}


function clearServiceSearchValues() {

    document
        .querySelectorAll(
            ".service-search-values " +
            'input[type="checkbox"]'
        )
        .forEach(input => {

            input.checked = false;
        });
}


function updateServiceSelectorUI() {

    const internetButton =
        document.getElementById(
            "internetServiceButton"
        );

    const mobilityButton =
        document.getElementById(
            "mobilityServiceButton"
        );


    if (internetButton) {

        const selected =
            selectedPrimaryService
            === "INTERNET";

        internetButton.classList.toggle(
            "selected",
            selected
        );

        internetButton.setAttribute(
            "aria-expanded",
            String(selected)
        );
    }


    if (mobilityButton) {

        const selected =
            selectedPrimaryService
            === "MOBILITY";

        mobilityButton.classList.toggle(
            "selected",
            selected
        );

        mobilityButton.setAttribute(
            "aria-expanded",
            String(selected)
        );
    }
}


function updateServiceSelectionSummary() {

    updateServiceConfirmButtons();

    const summary =
        document.getElementById(
            "serviceSelectionSummary"
        );

    if (!summary) {
        return;
    }


    const text =
        summary.querySelector("span");

    const services =
        getConfiguredServices();


    if (!services.length) {

        summary.classList.remove(
            "has-selection"
        );

        if (text) {
            text.textContent =
                "No required service selected";
        }

        return;
    }


    summary.classList.add(
        "has-selection"
    );


    if (text) {

        text.textContent =
            "Required: "
            + services
                .map(formatServiceLabel)
                .join(" + ");
    }
}


function formatServiceLabel(service) {

    const labels = {
        INTERNET: "Internet",
        MOBILITY: "Mobility",
        TV: "TV",
        PHONE: "Home Phone",
        SUBSCRIPTION: "Subs"
    };

    return labels[service] || service;
}


function resetRequiredServiceSelector() {

    selectedPrimaryService = "";
    selectedServiceMode = "";

    selectedServiceAddons.clear();

    closeAllServicePanels();
    clearServiceSearchValues();


    document
        .querySelectorAll(
            ".service-mode-option, " +
            ".service-addon-option, " +
            ".service-primary-card"
        )
        .forEach(element => {

            element.classList.remove(
                "selected"
            );
        });


    setAddonsVisibility(
        document.getElementById(
            "internetAddons"
        ),
        false
    );

    setAddonsVisibility(
        document.getElementById(
            "mobilityAddons"
        ),
        false
    );


    updateServiceSelectionSummary();
}


async function searchAccount() {

    const searchButton =
        document.querySelector(".search-btn");

    try {

        if (searchButton) {
            searchButton.disabled = true;
            searchButton.textContent = "Searching...";
        }

		const params = new URLSearchParams();
        if (
            selectedServiceMode
            === "INTERNET_OTHER"
            && selectedServiceAddons.size === 0
        ) {
        
            alert(
                "Please choose at least one " +
                "additional Internet service."
            );
        
            return;
        }
        
        
        if (
            selectedServiceMode
            === "MOBILITY_OTHER"
            && selectedServiceAddons.size === 0
        ) {
        
            alert(
                "Please choose at least one " +
                "additional Mobility service."
            );
        
            return;
        }
		/* Brand filter */
		addSearchParameter(
		    params,
		    "brand",
		    getFieldValue("brand")
		);

		addSearchParameter(
		    params,
		    "username",
		    getFieldValue("username")
		);
		addSearchParameter(
		    params,
		    "internetB1",
		    getFieldValue("internetB1")
		);

        addSearchParameter(
            params,
            "mobileNumber",
            getFieldValue("mobileNumber")
        );

		addSearchParameter(
		    params,
		    "customerType",
		    getFieldValue("customerType")
		);

        addSearchParameter(
            params,
            "status",
            getFieldValue("status")
        );

        addSearchParameter(
            params,
            "internetPlatform",
            getFieldValue("internetPlatform")
        );

        addSearchParameter(
            params,
            "province",
            getFieldValue("province")
        );

        addSearchParameter(
            params,
            "serviceMode",
            selectedServiceMode
        );

        getSelectedServices().forEach(service => {
            params.append("services", service);
        });

        const queryString = params.toString();

        const url = queryString
                ? `/api/search?${queryString}`
                : "/api/search";

        console.log("Search request:", url);

        const response = await fetch(url);

        if (!response.ok) {
            throw new Error(
                `Search failed with status ${response.status}`
            );
        }

        const data = await response.json();
        console.log("Search results from backend:", data);

        searchResults =
                Array.isArray(data) ? data : [];

        displaySearchResults(searchResults);

    } catch (error) {

        console.error("Account search failed:", error);

        showResultsMessage(
            "Unable to load accounts. Check the browser console."
        );

    } finally {

        if (searchButton) {
            searchButton.disabled = false;
            searchButton.textContent = "Search";
        }
    }
}
function displaySearchResults(accounts) {
    const body = document.getElementById("resultsBody");
    const count = document.getElementById("accountCount");
    selectedAccount = null; updateActionButtons();
    if (!body) return;
    if (count) count.textContent = `${accounts.length} account(s)`;
    if (!accounts.length) { showResultsMessage("No matching account was found."); return; }
    body.innerHTML = "";
    accounts.forEach(account => {
        const row = document.createElement("tr");
        row.innerHTML = `
        <td>
            ${escapeHtml(account.mobilityAccountNumber)}
        </td>
    
        <td>
            ${escapeHtml(account.username)}
        </td>
    
        <td>
            ${escapeHtml(account.residentialAccountNumber)}
        </td>
    
        <td>
            ${escapeHtml(account.internetB1)}
        </td>
    
        <td>
            ${escapeHtml(account.mobileNumber)}
        </td>
    
        <td>
            ${escapeHtml(account.phoneNumber)}
        </td>
    
        <td>
            <span class="status-badge ${getStatusBadgeClass(account.status)}">
                ${escapeHtml(account.status)}
            </span>
        </td>
    
        <td>
            ${escapeHtml(
                formatServicesForText(account.services)
            )}
        </td>
    
        <td>
            ${escapeHtml(account.internetPlatform)}
        </td>
    
        <td>
            ${escapeHtml(account.province)}
        </td>
    
        <td>
            ${escapeHtml(account.availability)}
        </td>
    `;
        row.addEventListener("click", () => selectAccount(row, account));
        body.appendChild(row);
    });
}

function selectAccount(row, account) {
    document.querySelectorAll("#resultsBody tr").forEach(item => item.classList.remove("selected-account"));
    row.classList.add("selected-account"); selectedAccount = account; updateActionButtons();
}

function updateActionButtons() {
    const ids=["viewDetailsButton","copyAccountButton","reserveAccountButton","releaseAccountButton"];
    const buttons=Object.fromEntries(ids.map(id=>[id,document.getElementById(id)]));
    const has=selectedAccount!==null;
    if(buttons.viewDetailsButton) buttons.viewDetailsButton.disabled=!has;
    if(buttons.copyAccountButton) buttons.copyAccountButton.disabled=!has;
    const availability=has?String(selectedAccount.availability||"").toUpperCase():"";
    if(buttons.reserveAccountButton) buttons.reserveAccountButton.disabled=!has||availability!=="AVAILABLE";
    if(buttons.releaseAccountButton) buttons.releaseAccountButton.disabled=!has||availability!=="RESERVED";
}

function clearFilters() {

    [
        "brand",
        "username",
		"internetB1",
        "mobileNumber",
        "customerType",
        "status",
        "internetPlatform",
        "province",
    ].forEach(id => {

        const el = document.getElementById(id);

        if (el) {
            el.value = "";
        }
    });

    /* Reset the custom Brand UI */
    resetBrandDropdown();
    resetQaDropdowns();
    resetRequiredServiceSelector();

    searchResults = [];
    selectedAccount = null;

    showResultsMessage(
        "Select your requirements and click Search."
    );
}
function openReportChangeModal() {

    const modal =
        document.getElementById(
            "reportChangeModal"
        );

    if (!modal) {
        return;
    }

    modal.classList.add(
        "modal-visible"
    );

    modal.setAttribute(
        "aria-hidden",
        "false"
    );

    document.body.classList.add(
        "modal-open"
    );
}


function closeReportChangeModal() {

    const modal =
        document.getElementById(
            "reportChangeModal"
        );

    if (!modal) {
        return;
    }

    modal.classList.remove(
        "modal-visible"
    );

    modal.setAttribute(
        "aria-hidden",
        "true"
    );

    document.body.classList.remove(
        "modal-open"
    );
}
function submitChangeReport() {

    const accountNumber =
        getFieldValue(
            "reportAccountNumber"
        );

    

    const mdn =
        getFieldValue(
            "reportMdn"
        );

    const changeDetails =
        getFieldValue(
            "reportChangeDetails"
        );


    if (!accountNumber) {

        alert(
            "Please enter the Account Number."
        );

        return;
    }


   


    if (!changeDetails) {

        alert(
            "Please describe what was changed."
        );

        return;
    }


    const changeReport = {

        accountNumber:
            accountNumber,

        mdn:
            mdn,

        changeDetails:
            changeDetails
    };


    console.log(
        "Account Change Report:",
        changeReport
    );


    alert(
        "Change report is ready to be submitted."
    );

    closeReportChangeModal();
}

function openAboutModal() {

    const modal =
        document.getElementById(
            "aboutModal"
        );

    if (!modal) {
        return;
    }

    modal.classList.add(
        "modal-visible"
    );

    modal.setAttribute(
        "aria-hidden",
        "false"
    );

    document.body.classList.add(
        "modal-open"
    );
}


function closeAboutModal() {

    const modal =
        document.getElementById(
            "aboutModal"
        );

    if (!modal) {
        return;
    }

    modal.classList.remove(
        "modal-visible"
    );

    modal.setAttribute(
        "aria-hidden",
        "true"
    );

    document.body.classList.remove(
        "modal-open"
    );
}

/* =====================================================
   HELP & SUPPORT MODAL
   ===================================================== */

function openHelpSupportModal() {

    const modal =
        document.getElementById(
            "helpSupportModal"
        );

    if (!modal) {
        return;
    }

    modal.classList.add(
        "modal-visible"
    );

    modal.setAttribute(
        "aria-hidden",
        "false"
    );

    document.body.classList.add(
        "modal-open"
    );
}


function closeHelpSupportModal() {

    const modal =
        document.getElementById(
            "helpSupportModal"
        );

    if (!modal) {
        return;
    }

    modal.classList.remove(
        "modal-visible"
    );

    modal.setAttribute(
        "aria-hidden",
        "true"
    );

    document.body.classList.remove(
        "modal-open"
    );
}
function openRequestAccountModal() {

    const modal =
        document.getElementById(
            "requestAccountModal"
        );

    if (!modal) {
        return;
    }

    modal.classList.add(
        "modal-visible"
    );

    modal.setAttribute(
        "aria-hidden",
        "false"
    );

    document.body.classList.add(
        "modal-open"
    );
}

function toggleRequestAccountDropdown(trigger) {
    const dropdown =
        trigger.closest(".request-account-dropdown");

    if (!dropdown) {
        return;
    }

    const shouldOpen = !dropdown.classList.contains("open");
    closeRequestAccountDropdowns();

    if (shouldOpen) {
        dropdown.classList.add("open");
        trigger.setAttribute("aria-expanded", "true");
    }
}

function closeRequestAccountDropdowns() {
    document
        .querySelectorAll(".request-account-dropdown.open")
        .forEach(dropdown => {
            dropdown.classList.remove("open");
            dropdown
                .querySelector(".brand-dropdown-trigger")
                .setAttribute("aria-expanded", "false");
        });
}

function selectRequestAccountDropdownOption(option) {
    if (!option) {
        return;
    }

    const dropdown =
        option.closest(".request-account-dropdown");
    const field =
        document.getElementById(dropdown.dataset.fieldId);
    const selectedText =
        document.getElementById(dropdown.dataset.selectedTextId);
    const selectedIcon =
        dropdown.querySelector(".request-dropdown-selected-icon");

    field.value = option.dataset.value || "";
    selectedText.textContent = option.dataset.label || "";

    if (option.dataset.logo) {
        const logo = document.createElement("img");
        logo.className = "brand-selected-logo";
        logo.src = option.dataset.logo;
        logo.alt = "";
        logo.setAttribute("aria-hidden", "true");
        selectedIcon.replaceChildren(logo);
    } else {
        const icon = document.createElement("i");
        icon.className =
            `fa-solid ${option.dataset.icon || "fa-list"}`;
        icon.setAttribute("aria-hidden", "true");
        selectedIcon.replaceChildren(icon);
    }

    dropdown
        .querySelectorAll(".brand-dropdown-option")
        .forEach(item => {
            const selected = item === option;
            item.classList.toggle("selected", selected);
            item.setAttribute("aria-selected", String(selected));
        });

    closeRequestAccountDropdowns();
    dropdown.querySelector(".brand-dropdown-trigger").focus();
}

function submitAccountRequest() {

    const brand =
        getFieldValue("requestBrand");

    const accountState =
        getFieldValue("requestAccountState");

    const customerType =
        getFieldValue("requestCustomerType");

    const province =
        getFieldValue("requestProvince");
		
		const accountType =
		getFieldValue("requestAccountType");

    const comments =
        getFieldValue("requestComments");

    const selectedService =
        document.querySelector(
            'input[name="requestServices"]:checked'
        );


    if (!brand) {

        alert(
            "Please select a Brand."
        );

        return;
    }


    if (!accountState) {

        alert(
            "Please select an Account State."
        );

        return;
    }


    if (!customerType) {

        alert(
            "Please select a Customer Type."
        );

        return;
    }


    if (!selectedService) {

        alert(
            "Please select the required Services."
        );

        return;
    }


    if (!province) {

        alert(
            "Please select a Province."
        );

        return;
    }


	const request = {
	    brand: brand,
	    accountState: accountState,
	    customerType: customerType,

	    // Optional
	    accountType: accountType,

	    services: selectedService.value,
	    province: province,
	    comments: comments
	};


    console.log(
        "New Account Request:",
        request
    );


    alert(
        "Account request is ready to be submitted."
    );

    closeRequestAccountModal();
}

function closeRequestAccountModal() {

    const modal =
        document.getElementById(
            "requestAccountModal"
        );

    if (!modal) {
        return;
    }

    modal.classList.remove(
        "modal-visible"
    );

    modal.setAttribute(
        "aria-hidden",
        "true"
    );

    document.body.classList.remove(
        "modal-open"
    );
    closeRequestAccountDropdowns();
}

function openVoidPaymentModal() {
    const modal = document.getElementById("voidPaymentModal");
    if (!modal) {
        return;
    }

    modal.classList.add("modal-visible");
    modal.setAttribute("aria-hidden", "false");
    document.body.classList.add("modal-open");
    document.getElementById("voidPaymentAccountNumber")?.focus();
}

function closeVoidPaymentModal() {
    const modal = document.getElementById("voidPaymentModal");
    if (!modal) {
        return;
    }

    modal.classList.remove("modal-visible");
    modal.setAttribute("aria-hidden", "true");
    document.body.classList.remove("modal-open");
    document.getElementById("voidPaymentCardNumber").value = "";
}

function submitVoidPaymentRequest() {
    const accountNumber = document
        .getElementById("voidPaymentAccountNumber")
        .value
        .trim();
    const cardNumber = document
        .getElementById("voidPaymentCardNumber")
        .value;

    if (!accountNumber) {
        alert("Please enter the Account Number.");
        return;
    }

    if (!/^\d{16}$/.test(cardNumber)) {
        document.getElementById("voidPaymentCardNumber").reportValidity();
        return;
    }

    alert("Void payment request is ready to be submitted.");
    closeVoidPaymentModal();
}

function openAppointmentModal() {
    const modal = document.getElementById("appointmentModal");
    if (!modal) {
        return;
    }

    const selectedDate = parseAppointmentDate(
        document.getElementById("appointmentDate").dataset.date
    );
    appointmentCalendarMonth = selectedDate
        ? new Date(selectedDate.getFullYear(), selectedDate.getMonth(), 1)
        : new Date(new Date().getFullYear(), new Date().getMonth(), 1);
    renderAppointmentCalendar();

    modal.classList.add("modal-visible");
    modal.setAttribute("aria-hidden", "false");
    document.body.classList.add("modal-open");
    modal.querySelector('input[name="appointmentBrand"]').focus();
}

function closeAppointmentModal() {
    const modal = document.getElementById("appointmentModal");
    if (!modal) {
        return;
    }

    modal.classList.remove("modal-visible");
    modal.setAttribute("aria-hidden", "true");
    document.body.classList.remove("modal-open");
    closeAppointmentCalendar();
    closeAppointmentTypeDropdown();
}

function submitAppointmentRequest() {
    const selectedBrand = document.querySelector(
        'input[name="appointmentBrand"]:checked'
    );
    const typeField = document.getElementById("appointmentType");
    const dateField = document.getElementById("appointmentDate");
    const selectedDate = dateField.dataset.date;

    if (!selectedBrand) {
        document.querySelector('input[name="appointmentBrand"]').reportValidity();
        return;
    }

    if (!typeField.value) {
        alert("Please select an appointment type.");
        document.getElementById("appointmentTypeDropdownTrigger").focus();
        return;
    }

    if (!selectedDate) {
        alert("Please select an appointment date.");
        return;
    }

    alert("Appointment request is ready to be submitted.");
    closeAppointmentModal();
}

function toggleAppointmentTypeDropdown() {
    const dropdown =
        document.getElementById("appointmentTypeDropdown");
    const trigger =
        document.getElementById("appointmentTypeDropdownTrigger");

    if (!dropdown || !trigger) {
        return;
    }

    const isOpen = dropdown.classList.toggle("open");
    trigger.setAttribute("aria-expanded", String(isOpen));
}

function closeAppointmentTypeDropdown() {
    const dropdown =
        document.getElementById("appointmentTypeDropdown");
    const trigger =
        document.getElementById("appointmentTypeDropdownTrigger");

    if (dropdown) {
        dropdown.classList.remove("open");
    }

    if (trigger) {
        trigger.setAttribute("aria-expanded", "false");
    }
}

function selectAppointmentTypeOption(option) {
    if (!option) {
        return;
    }

    const typeField =
        document.getElementById("appointmentType");
    const selectedText =
        document.getElementById("appointmentTypeSelectedText");
    const options =
        document.querySelectorAll(
            "#appointmentTypeDropdownMenu .brand-dropdown-option"
        );

    typeField.value = option.dataset.value || "";
    selectedText.textContent = option.dataset.label || "Select type";

    options.forEach(item => {
        const selected = item === option;
        item.classList.toggle("selected", selected);
        item.setAttribute("aria-selected", String(selected));
    });

    closeAppointmentTypeDropdown();
    document.getElementById("appointmentTypeDropdownTrigger").focus();
}

let appointmentCalendarMonth =
    new Date(new Date().getFullYear(), new Date().getMonth(), 1);

function formatAppointmentDate(date) {
    return date.toLocaleDateString(undefined, {
        month: "long",
        day: "numeric",
        year: "numeric"
    });
}

function formatAppointmentDateValue(date) {
    const year = date.getFullYear();
    const month = String(date.getMonth() + 1).padStart(2, "0");
    const day = String(date.getDate()).padStart(2, "0");
    return `${year}-${month}-${day}`;
}

function parseAppointmentDate(value) {
    if (!value || !/^\d{4}-\d{2}-\d{2}$/.test(value)) {
        return null;
    }

    const [year, month, day] = value.split("-").map(Number);
    return new Date(year, month - 1, day);
}

function renderAppointmentCalendar() {
    const monthHeading =
        document.getElementById("appointmentCalendarMonth");
    const daysContainer =
        document.getElementById("appointmentCalendarDays");

    if (!monthHeading || !daysContainer) {
        return;
    }

    const selectedDate =
        document.getElementById("appointmentDate").dataset.date;
    const today = new Date();
    today.setHours(0, 0, 0, 0);
    const firstOfMonth = new Date(
        appointmentCalendarMonth.getFullYear(),
        appointmentCalendarMonth.getMonth(),
        1
    );
    const gridStart = new Date(firstOfMonth);
    gridStart.setDate(gridStart.getDate() - firstOfMonth.getDay());
    const daysInMonth = new Date(
        appointmentCalendarMonth.getFullYear(),
        appointmentCalendarMonth.getMonth() + 1,
        0
    ).getDate();
    const visibleDayCount =
        Math.ceil((firstOfMonth.getDay() + daysInMonth) / 7) * 7;

    monthHeading.textContent =
        appointmentCalendarMonth.toLocaleDateString(undefined, {
            month: "long",
            year: "numeric"
        });
    document.querySelectorAll("[data-calendar-shift]").forEach(button => {
        button.disabled =
            Number(button.dataset.calendarShift) < 0
            && appointmentCalendarMonth.getFullYear() === today.getFullYear()
            && appointmentCalendarMonth.getMonth() === today.getMonth();
    });

    daysContainer.replaceChildren();

    for (let index = 0; index < visibleDayCount; index++) {
        const date = new Date(gridStart);
        date.setDate(gridStart.getDate() + index);
        date.setHours(0, 0, 0, 0);

        const dateValue = formatAppointmentDateValue(date);
        const dayButton = document.createElement("button");
        dayButton.type = "button";
        dayButton.className = "appointment-calendar-day";
        dayButton.setAttribute("role", "gridcell");
        dayButton.setAttribute(
            "aria-label",
            formatAppointmentDate(date)
        );
        dayButton.dataset.calendarDate = dateValue;
        dayButton.textContent = String(date.getDate());

        if (date.getMonth() !== appointmentCalendarMonth.getMonth()) {
            dayButton.classList.add("is-outside-month");
        }

        if (dateValue === selectedDate) {
            dayButton.classList.add("is-selected");
            dayButton.setAttribute("aria-pressed", "true");
        }

        if (dateValue === formatAppointmentDateValue(today)) {
            dayButton.classList.add("is-today");
        }

        if (date < today) {
            dayButton.disabled = true;
        }

        daysContainer.appendChild(dayButton);
    }
}

function openAppointmentCalendar() {
    const calendar =
        document.getElementById("appointmentCalendar");
    const dateField =
        document.getElementById("appointmentDate");
    const toggle =
        document.getElementById("appointmentCalendarToggle");

    if (!calendar || !dateField || !toggle) {
        return;
    }

    calendar.classList.add("is-open");
    calendar.setAttribute("aria-hidden", "false");
    dateField.setAttribute("aria-expanded", "true");
    toggle.setAttribute("aria-expanded", "true");
    renderAppointmentCalendar();
    positionAppointmentCalendar();
}

function closeAppointmentCalendar() {
    const calendar =
        document.getElementById("appointmentCalendar");
    const dateField =
        document.getElementById("appointmentDate");
    const toggle =
        document.getElementById("appointmentCalendarToggle");

    if (!calendar || !dateField || !toggle) {
        return;
    }

    calendar.classList.remove("is-open");
    calendar.setAttribute("aria-hidden", "true");
    dateField.setAttribute("aria-expanded", "false");
    toggle.setAttribute("aria-expanded", "false");
}

function toggleAppointmentCalendar() {
    const calendar =
        document.getElementById("appointmentCalendar");

    if (calendar?.classList.contains("is-open")) {
        closeAppointmentCalendar();
    } else {
        openAppointmentCalendar();
    }
}

function positionAppointmentCalendar() {
    const calendar =
        document.getElementById("appointmentCalendar");

    if (!calendar?.classList.contains("is-open")) {
        return;
    }

    const dateField =
        document.getElementById("appointmentDate");
    const picker =
        dateField.closest(".appointment-date-picker");
    const modalBody =
        calendar.closest(".account-modal-body");
    const fieldRect = dateField.getBoundingClientRect();
    const pickerRect = picker.getBoundingClientRect();
    const bodyRect = modalBody.getBoundingClientRect();
    const calendarWidth = calendar.offsetWidth;
    const calendarHeight = calendar.offsetHeight;
    const minimumTop = bodyRect.top + 8;
    const maximumTop = bodyRect.bottom - calendarHeight - 8;
    const desiredTop = fieldRect.bottom + 8;
    const top = maximumTop < minimumTop
        ? minimumTop
        : Math.min(Math.max(desiredTop, minimumTop), maximumTop);
    const viewportLeft = Math.min(
        Math.max(8, fieldRect.right - calendarWidth),
        window.innerWidth - calendarWidth - 8
    );

    calendar.style.top = `${top - pickerRect.top}px`;
    calendar.style.left = `${viewportLeft - pickerRect.left}px`;
}

function selectAppointmentDate(value) {
    const date = parseAppointmentDate(value);
    const dateField = document.getElementById("appointmentDate");

    if (!date || date < new Date(
        new Date().getFullYear(),
        new Date().getMonth(),
        new Date().getDate()
    )) {
        return;
    }

    dateField.dataset.date = value;
    dateField.value = formatAppointmentDate(date);
    closeAppointmentCalendar();
}

const appointmentCalendarToggle =
    document.getElementById("appointmentCalendarToggle");

if (appointmentCalendarToggle) {
    appointmentCalendarToggle.addEventListener(
        "click",
        toggleAppointmentCalendar
    );
}

const appointmentDateField =
    document.getElementById("appointmentDate");

if (appointmentDateField) {
    appointmentDateField.addEventListener(
        "click",
        toggleAppointmentCalendar
    );
    appointmentDateField.addEventListener("keydown", event => {
        if (event.key === "Enter" || event.key === " ") {
            event.preventDefault();
            toggleAppointmentCalendar();
        }
    });
    window.addEventListener("resize", positionAppointmentCalendar);
    window.addEventListener("scroll", positionAppointmentCalendar, true);
}

const appointmentModalBody =
    document.querySelector("#appointmentModal .account-modal-body");

if (appointmentModalBody) {
    appointmentModalBody.addEventListener(
        "scroll",
        positionAppointmentCalendar
    );
}

const appointmentCalendarDays =
    document.getElementById("appointmentCalendarDays");

if (appointmentCalendarDays) {
    appointmentCalendarDays.addEventListener("click", event => {
        const dayButton =
            event.target.closest("[data-calendar-date]");
        if (dayButton && !dayButton.disabled) {
            selectAppointmentDate(dayButton.dataset.calendarDate);
        }
    });
}

document.querySelectorAll("[data-calendar-shift]").forEach(button => {
    button.addEventListener("click", () => {
        appointmentCalendarMonth = new Date(
            appointmentCalendarMonth.getFullYear(),
            appointmentCalendarMonth.getMonth()
                + Number(button.dataset.calendarShift),
            1
        );
        renderAppointmentCalendar();
    });
});

const appointmentCalendarToday =
    document.getElementById("appointmentCalendarToday");

if (appointmentCalendarToday) {
    appointmentCalendarToday.addEventListener("click", () => {
        const today = new Date();
        selectAppointmentDate(formatAppointmentDateValue(today));
    });
}

document.addEventListener("click", event => {
    const calendar =
        document.getElementById("appointmentCalendar");

    if (
        calendar?.classList.contains("is-open")
        && !event.target.closest(".appointment-date-picker")
    ) {
        closeAppointmentCalendar();
    }
});

const voidPaymentCardNumber =
    document.getElementById("voidPaymentCardNumber");

if (voidPaymentCardNumber) {
    voidPaymentCardNumber.addEventListener("input", () => {
        voidPaymentCardNumber.value =
            voidPaymentCardNumber.value.replace(/\D/g, "").slice(0, 16);
    });
}

function viewSelectedAccount() {

    if (!selectedAccount) {
        alert("Please select an account first.");
        return;
    }

	setDetailValue(
	    "detailMobilityAccount",
	    selectedAccount.mobilityAccountNumber
	);

    setDetailValue(
        "detailUsername",
        selectedAccount.username
    );

    setDetailValue(
        "detailResidentialAccount",
        selectedAccount.residentialAccountNumber
    );

    setDetailValue(
        "detailStatus",
        selectedAccount.status
    );

    setDetailValue(
        "detailServices",
        formatServicesForText(
            selectedAccount.services
        )
    );

    setDetailValue(
        "detailInternetB1",
        selectedAccount.internetB1
    );

    setDetailValue(
        "detailInternetPlatform",
        selectedAccount.internetPlatform
    );

    setDetailValue(
        "detailMobileNumber",
        selectedAccount.mobileNumber
    );

    setDetailValue(
        "detailPhoneNumber",
        selectedAccount.phoneNumber
    );

	setDetailValue(
	    "detailAddress",
	    selectedAccount.address
	);

	setDetailValue(
	    "detailProvince",
	    selectedAccount.province
	);

	setDetailValue(
	    "detailPostalCode",
	    selectedAccount.postalCode
	);

	


    const username =
        getDisplayValue(selectedAccount.username);

		const mobilityAccount =
		getDisplayValue(selectedAccount.mobilityAccountNumber);

    const summaryUsername =
        document.getElementById("detailsUsername");

    const summaryAccountId =
        document.getElementById("detailsAccountId");

    const accountInitial =
        document.getElementById("detailsAccountInitial");

    if (summaryUsername) {
        summaryUsername.textContent = username;
    }

	if (summaryAccountId) {
	    summaryAccountId.textContent =
	        `Mobility Account: ${mobilityAccount}`;
	}

    if (accountInitial) {

        const initial =
            username !== "Not available"
                ? username.charAt(0).toUpperCase()
                : "A";

        accountInitial.textContent = initial;
    }


    updateDetailsAvailabilityBadge(
        selectedAccount.availability
    );


    const modal =
        document.getElementById(
            "accountDetailsModal"
        );

    if (modal) {

        modal.classList.add("modal-visible");

        modal.setAttribute(
            "aria-hidden",
            "false"
        );

        document.body.classList.add(
            "modal-open"
        );
    }
}
function closeAccountDetails() {

    const modal =
        document.getElementById(
            "accountDetailsModal"
        );

    if (!modal) {
        return;
    }

    modal.classList.remove("modal-visible");

    modal.setAttribute(
        "aria-hidden",
        "true"
    );

    document.body.classList.remove(
        "modal-open"
    );
}


function setDetailValue(
        elementId,
        value) {

    const element =
        document.getElementById(elementId);

    if (element) {
        element.textContent =
            getDisplayValue(value);
    }
}


function getDisplayValue(value) {

    if (value === null
            || value === undefined
            || String(value).trim() === "") {

        return "Not available";
    }

    return String(value).trim();
}


function updateDetailsAvailabilityBadge(
        availability) {

    const badge =
        document.getElementById(
            "detailsAvailabilityBadge"
        );

    if (!badge) {
        return;
    }

    const value = getDisplayValue(
        availability
    ).toUpperCase();

    badge.textContent = value;

    badge.classList.remove(
        "badge-available",
        "badge-reserved",
        "badge-unavailable",
        "badge-check"
    );

    if (value === "AVAILABLE") {
        badge.classList.add(
            "badge-available"
        );
    } else if (value === "RESERVED") {
        badge.classList.add(
            "badge-reserved"
        );
    } else if (value === "UNAVAILABLE") {
        badge.classList.add(
            "badge-unavailable"
        );
    } else if (value === "REQUIRES_CHECK") {
        badge.classList.add(
            "badge-check"
        );
    }
}
async function copyDetailValue(elementId, button) {

    const element = document.getElementById(elementId);

    if (!element) {
        return;
    }

    const value = element.textContent.trim();

    if (!value || value === "Not available") {
        return;
    }

    try {

        await navigator.clipboard.writeText(value);

        const icon =
            button.querySelector(".field-copy-icon");

        const originalLabel =
            button.getAttribute("aria-label");

        const originalTitle =
            button.title;

        if (icon) {
            icon.classList.remove("fa-copy");
            icon.classList.add("fa-check");
        }

        button.setAttribute("aria-label", "Value copied");
        button.title = "Copied";
        button.classList.add("copied");

        setTimeout(() => {
            if (icon) {
                icon.classList.remove("fa-check");
                icon.classList.add("fa-copy");
            }

            button.setAttribute("aria-label", originalLabel);
            button.title = originalTitle;
            button.classList.remove("copied");
        }, 1200);

    } catch (error) {

        console.error(
            "Unable to copy value:",
            error
        );
    }
}
async function copySupportEmail(
    email,
    button
) {

    const icon =
        button.querySelector(".support-copy-icon");

    const originalLabel =
        button.getAttribute("aria-label");

    try {
        await navigator.clipboard.writeText(email);

        if (icon) {
            icon.classList.remove("fa-copy");
            icon.classList.add("fa-check");
        }

        button.setAttribute("aria-label", "Email copied");
        button.title = "Copied";
        button.classList.add("copied");

        setTimeout(() => {
            if (icon) {
                icon.classList.remove("fa-check");
                icon.classList.add("fa-copy");
            }

            button.setAttribute("aria-label", originalLabel);
            button.title = "Copy email address";
            button.classList.remove("copied");
        }, 1500);
    } catch (error) {
        console.error("Unable to copy support email:", error);
        button.setAttribute("aria-label", "Unable to copy email address");
        button.title = "Unable to copy";
    }
}

async function copyDetailsFromModal() {

    if (!selectedAccount) {
        return;
    }

    const information =
        buildAccountText(selectedAccount);

    try {

        await navigator.clipboard.writeText(
            information
        );

        const copyButton =
            document.querySelector(
                ".modal-copy-button"
            );

        if (copyButton) {
            const icon =
                copyButton.querySelector(".modal-copy-icon");

            const originalLabel =
                copyButton.getAttribute("aria-label");

            if (icon) {
                icon.classList.remove("fa-copy");
                icon.classList.add("fa-check");
            }

            copyButton.setAttribute(
                "aria-label",
                "Account information copied"
            );
            copyButton.title = "Copied";
            copyButton.classList.add("copied");

            setTimeout(() => {
                if (icon) {
                    icon.classList.remove("fa-check");
                    icon.classList.add("fa-copy");
                }

                copyButton.setAttribute(
                    "aria-label",
                    originalLabel
                );
                copyButton.title =
                    "Copy all account information";
                copyButton.classList.remove("copied");
            }, 1800);
        }

    } catch (error) {

        console.error(
            "Unable to copy account information:",
            error
        );

        alert(
            "Unable to copy the account information."
        );
    }
}
async function copySelectedAccount(){if(!selectedAccount)return;try{await navigator.clipboard.writeText(buildAccountText(selectedAccount));alert("Account information copied successfully.");}catch(e){alert("Unable to copy the account information.");}}
async function reserveSelectedAccount() {

    if (!selectedAccount) {
        alert("Please select an account first.");
        return;
    }

    const currentAvailability = String(
        selectedAccount.availability || ""
    ).toUpperCase();

    if (currentAvailability !== "AVAILABLE") {
        alert(
            "Only an AVAILABLE account can be reserved."
        );
        return;
    }

    await updateAccountAvailability("RESERVED");
}


async function releaseSelectedAccount() {

    if (!selectedAccount) {
        alert("Please select an account first.");
        return;
    }

    const currentAvailability = String(
        selectedAccount.availability || ""
    ).toUpperCase();

    if (currentAvailability !== "RESERVED") {
        alert(
            "Only a RESERVED account can be released."
        );
        return;
    }

    await updateAccountAvailability("AVAILABLE");
}
async function updateAccountAvailability(
        newAvailability) {

    const reserveButton =
            document.getElementById(
                "reserveAccountButton"
            );

    const releaseButton =
            document.getElementById(
                "releaseAccountButton"
            );

    try {

        if (reserveButton) {
            reserveButton.disabled = true;
        }

        if (releaseButton) {
            releaseButton.disabled = true;
        }

        const accountId = encodeURIComponent(
            selectedAccount.accountId
        );

        const response = await fetch(
            `/api/accounts/${accountId}/availability`,
            {
                method: "PUT",

                headers: {
                    "Content-Type": "application/json"
                },

                body: JSON.stringify({
                    availability: newAvailability
                })
            }
        );

        if (!response.ok) {

            let errorMessage =
                    "Unable to update the account.";

            try {
                const errorData =
                        await response.json();

                errorMessage =
                        errorData.message
                        || errorData.detail
                        || errorMessage;

            } catch (jsonError) {
                console.error(
                    "Unable to read the error response:",
                    jsonError
                );
            }

            throw new Error(errorMessage);
        }

        const updatedAccount =
                await response.json();

        /*
         * Update the account stored in the current
         * search results.
         */
        const accountIndex =
                searchResults.findIndex(account =>
                    String(account.accountId)
                        .toLowerCase()
                    ===
                    String(updatedAccount.accountId)
                        .toLowerCase()
                );

        if (accountIndex >= 0) {
            searchResults[accountIndex] =
                    updatedAccount;
        }

        /*
         * Redisplay the result table with the new
         * Availability value.
         */
        displaySearchResults(searchResults);

        /*
         * Select the updated account again.
         */
        const updatedRow =
                document.querySelector(
                    `#resultsBody tr:nth-child(${
                        accountIndex + 1
                    })`
                );

        if (updatedRow && accountIndex >= 0) {
            selectAccount(
                updatedRow,
                searchResults[accountIndex]
            );
        }

        const message =
                newAvailability === "RESERVED"
                ? "Account reserved successfully."
                : "Account released successfully.";

        alert(message);

    } catch (error) {

        console.error(
            "Availability update failed:",
            error
        );

        alert(
            error.message
            || "Unable to update the account."
        );

        updateActionButtons();
    }
}

function buildAccountText(a){return `Account ID: ${a.accountId||""}
Username: ${a.username||""}
Residential Account: ${a.residentialAccountNumber || ""}
Internet B1: ${a.internetB1||""}
Mobile Number: ${a.mobileNumber||""}
Phone Number: ${a.phoneNumber||""}
Status: ${a.status||""}
Services: ${formatServicesForText(a.services)}
Internet Platform: ${a.internetPlatform||""}
Address: ${a.address||""}
Province: ${a.province||""}
Availability: ${a.availability||""}`;}
function getFieldValue(id){const el=document.getElementById(id);return el?el.value.trim():"";}
function addSearchParameter(params,name,value){if(value)params.append(name,value);}
function getSelectedServices(){return Array.from(document.querySelectorAll('.required-services input[type="checkbox"]:checked')).map(cb=>cb.value);}
function showResultsMessage(message){const body=document.getElementById("resultsBody");const count=document.getElementById("accountCount");if(count)count.textContent="0 account(s)";if(body)body.innerHTML=`<tr class="empty-results-row"><td colspan="11">${escapeHtml(message)}</td></tr>`;selectedAccount=null;updateActionButtons();}
function formatServicesForText(services){return Array.isArray(services)?services.join(", "):(services||"");}

/* =====================================================
   STATUS BADGES
   ===================================================== */

   function getStatusBadgeClass(status) {

    const normalizedStatus =
        String(status || "")
            .trim()
            .toUpperCase();

    switch (normalizedStatus) {

        case "ACTIVE":
            return "status-active";

        case "CANCELLED":
        case "CANCELED":
            return "status-cancelled";

        case "SUSPENDED":
            return "status-suspended";

        case "PENDING":
            return "status-pending";

        default:
            return "status-default";
    }
}



function escapeHtml(value){return String(value??"").replaceAll("&","&amp;").replaceAll("<","&lt;").replaceAll(">","&gt;").replaceAll('"',"&quot;").replaceAll("'","&#039;");}

function updateSidebarToggleState() {
    const appLayout =
        document.querySelector(".app-layout");

    const toggleButton =
        document.getElementById("sidebarToggleButton");

    if (!appLayout || !toggleButton) {
        return;
    }

    const isCompactLaptop =
        window.matchMedia(
            "(min-width: 981px) and (max-width: 1440px)"
        ).matches;

    const isMobile =
        window.matchMedia("(max-width: 980px)").matches;

    const isExpanded =
        isMobile
            ? false
            : isCompactLaptop
                ? appLayout.classList.contains("sidebar-expanded")
                : !appLayout.classList.contains("sidebar-collapsed");

    toggleButton.setAttribute(
        "aria-expanded",
        String(isExpanded)
    );
    toggleButton.setAttribute(
        "aria-label",
        isExpanded ? "Collapse sidebar" : "Expand sidebar"
    );
    toggleButton.title =
        isExpanded ? "Collapse sidebar" : "Expand sidebar";

    const icon =
        toggleButton.querySelector("i");

    if (icon) {
        icon.classList.toggle("fa-angles-left", isExpanded);
        icon.classList.toggle("fa-angles-right", !isExpanded);
    }
}

function toggleSidebar() {
    const appLayout =
        document.querySelector(".app-layout");

    if (!appLayout || window.innerWidth <= 980) {
        return;
    }

    const isCompactLaptop =
        window.matchMedia(
            "(min-width: 981px) and (max-width: 1440px)"
        ).matches;

    if (isCompactLaptop) {
        appLayout.classList.toggle("sidebar-expanded");
            appLayout.classList.remove("sidebar-collapsed");
    } else {
        appLayout.classList.toggle("sidebar-collapsed");
            appLayout.classList.remove("sidebar-expanded");
    }

    updateSidebarToggleState();
}

const sidebarToggleButton =
    document.getElementById("sidebarToggleButton");

if (sidebarToggleButton) {
    sidebarToggleButton.addEventListener("click", toggleSidebar);
    window.addEventListener("resize", updateSidebarToggleState);
    updateSidebarToggleState();
}

const themeButton=document.getElementById("themeToggle");
const themeIcon=document.getElementById("themeIcon");
if(themeButton){themeButton.addEventListener("click",()=>{document.body.classList.toggle("light-mode");if(themeIcon){themeIcon.innerHTML=document.body.classList.contains("light-mode")?'<circle cx="12" cy="12" r="4" stroke="white" stroke-width="2" fill="none"/><line x1="12" y1="2" x2="12" y2="5" stroke="white" stroke-width="2"/><line x1="12" y1="19" x2="12" y2="22" stroke="white" stroke-width="2"/><line x1="2" y1="12" x2="5" y2="12" stroke="white" stroke-width="2"/><line x1="19" y1="12" x2="22" y2="12" stroke="white" stroke-width="2"/>':'<path d="M21 12.79A9 9 0 1111.21 3 7 7 0 0021 12.79Z" stroke="white" stroke-width="2" stroke-linecap="round" stroke-linejoin="round" fill="none"/>';}});}
/* Close custom dropdowns when clicking elsewhere */

document.addEventListener(
    "click",
    event => {

        const brandDropdown =
            document.getElementById(
                "brandDropdown"
            );

        if (
            brandDropdown &&
            !brandDropdown.contains(event.target)
        ) {
            closeBrandDropdown();
        }

        if (
            !event.target.closest(".qa-dropdown")
        ) {
            closeAllQaDropdowns();
        }
    }
);

/* Close custom dropdowns with Escape */

document.addEventListener(
    "keydown",
    event => {

        if (event.key === "Escape") {
            closeBrandDropdown();
            closeAllQaDropdowns();
            const voidPaymentModal =
                document.getElementById("voidPaymentModal");
            const appointmentModal =
                document.getElementById("appointmentModal");
            const requestAccountModal =
                document.getElementById("requestAccountModal");
            const openRequestDropdown =
                document.querySelector(
                    "#requestAccountModal .request-account-dropdown.open"
                );

            if (
                requestAccountModal?.classList.contains("modal-visible")
                && openRequestDropdown
            ) {
                closeRequestAccountDropdowns();
                openRequestDropdown
                    .querySelector(".brand-dropdown-trigger")
                    .focus();
            } else if (voidPaymentModal?.classList.contains("modal-visible")) {
                closeVoidPaymentModal();
            } else if (appointmentModal?.classList.contains("modal-visible")) {
                const typeDropdown =
                    document.getElementById("appointmentTypeDropdown");
                const calendar =
                    document.getElementById("appointmentCalendar");

                if (typeDropdown?.classList.contains("open")) {
                    closeAppointmentTypeDropdown();
                    document.getElementById(
                        "appointmentTypeDropdownTrigger"
                    ).focus();
                } else if (calendar?.classList.contains("is-open")) {
                    closeAppointmentCalendar();
                } else {
                    closeAppointmentModal();
                }
            }
        }
    }
);

const requestAccountButton =
    document.getElementById("requestAccountButton");

if (requestAccountButton) {

    requestAccountButton.addEventListener(
        "click",
        openRequestAccountModal
    );
}

const voidPaymentButton =
    document.getElementById("voidPaymentButton");

if (voidPaymentButton) {
    voidPaymentButton.addEventListener("click", openVoidPaymentModal);
}

const appointmentButton =
    document.getElementById("appointmentButton");

if (appointmentButton) {
    appointmentButton.addEventListener("click", openAppointmentModal);
}

const reportChangeButton =
    document.getElementById(
        "reportChangeButton"
    );

if (reportChangeButton) {

    reportChangeButton.addEventListener(
        "click",
        openReportChangeModal
    );
}

const aboutButton =
    document.getElementById(
        "aboutButton"
    );

if (aboutButton) {

    aboutButton.addEventListener(
        "click",
        openAboutModal
    );
}

const helpSupportButton =
    document.getElementById(
        "helpSupportButton"
    );

if (helpSupportButton) {

    helpSupportButton.addEventListener(
        "click",
        openHelpSupportModal
    );
}
/* Close Brand dropdown when clicking elsewhere */

document.addEventListener(
    "click",
    event => {

        const dropdown =
            document.getElementById(
                "brandDropdown"
            );

        if (
            dropdown
            && !dropdown.contains(
                event.target
            )
        ) {
            closeBrandDropdown();
        }

        const appointmentTypeDropdown =
            document.getElementById("appointmentTypeDropdown");

        if (
            appointmentTypeDropdown
            && !appointmentTypeDropdown.contains(event.target)
        ) {
            closeAppointmentTypeDropdown();
        }

        document
            .querySelectorAll(".request-account-dropdown")
            .forEach(dropdown => {
                if (!dropdown.contains(event.target)) {
                    dropdown.classList.remove("open");
                    dropdown
                        .querySelector(".brand-dropdown-trigger")
                        .setAttribute("aria-expanded", "false");
                }
            });
    }
);


/* Brand dropdown keyboard support */

document.addEventListener(
    "keydown",
    event => {

        if (event.key === "Escape") {
            closeBrandDropdown();
        }
    }
);