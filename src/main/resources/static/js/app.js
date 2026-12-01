let selectedAccount = null;
let searchResults = [];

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
            ".brand-dropdown-option"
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
            ".brand-dropdown-option"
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
async function searchAccount() {

    const searchButton =
        document.querySelector(".search-btn");

    try {

        if (searchButton) {
            searchButton.disabled = true;
            searchButton.textContent = "Searching...";
        }

		const params = new URLSearchParams();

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

        console.log("Search results:", data);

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
        row.innerHTML = `<td>${escapeHtml(account.mobilityAccountNumber)}</td><td>${escapeHtml(account.username)}</td><td>${escapeHtml(account.residentialAccountNumber)}</td><td>${escapeHtml(account.internetB1)}</td><td>${escapeHtml(account.mobileNumber)}</td><td>${escapeHtml(account.phoneNumber)}</td><td>${escapeHtml(account.status)}</td><td>${escapeHtml(formatServicesForText(account.services))}</td><td>${escapeHtml(account.internetPlatform)}</td><td>${escapeHtml(account.province)}</td><td>${escapeHtml(account.availability)}</td>`;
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


    document.querySelectorAll(
        '.required-services input[type="checkbox"]'
    ).forEach(cb => cb.checked = false);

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

		button.textContent = "✓";
		button.classList.add("copied");

		setTimeout(() => {
		    button.textContent = "Copy";
		    button.classList.remove("copied");
		}, 1200);

    } catch (error) {

        console.error(
            "Unable to copy value:",
            error
        );
    }
}
function copySupportEmail(
    email,
    button
) {

    navigator.clipboard.writeText(
        email
    );

    const originalText =
        button.textContent;

    button.textContent =
        "Copied";

    button.classList.add(
        "copied"
    );

    setTimeout(
        () => {

            button.textContent =
                originalText;

            button.classList.remove(
                "copied"
            );

        },
        1500
    );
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

            const originalText =
                copyButton.textContent;

            copyButton.textContent =
                "Copied successfully";

            setTimeout(() => {
                copyButton.textContent =
                    originalText;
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
Province: ${a.province||""}
Availability: ${a.availability||""}`;}
function getFieldValue(id){const el=document.getElementById(id);return el?el.value.trim():"";}
function addSearchParameter(params,name,value){if(value)params.append(name,value);}
function getSelectedServices(){return Array.from(document.querySelectorAll('.required-services input[type="checkbox"]:checked')).map(cb=>cb.value);}
function showResultsMessage(message){const body=document.getElementById("resultsBody");const count=document.getElementById("accountCount");if(count)count.textContent="0 account(s)";if(body)body.innerHTML=`<tr class="empty-results-row"><td colspan="11">${escapeHtml(message)}</td></tr>`;selectedAccount=null;updateActionButtons();}
function formatServicesForText(services){return Array.isArray(services)?services.join(", "):(services||"");}
function escapeHtml(value){return String(value??"").replaceAll("&","&amp;").replaceAll("<","&lt;").replaceAll(">","&gt;").replaceAll('"',"&quot;").replaceAll("'","&#039;");}

const themeButton=document.getElementById("themeToggle");
const themeIcon=document.getElementById("themeIcon");
if(themeButton){themeButton.addEventListener("click",()=>{document.body.classList.toggle("light-mode");if(themeIcon){themeIcon.innerHTML=document.body.classList.contains("light-mode")?'<circle cx="12" cy="12" r="4" stroke="white" stroke-width="2" fill="none"/><line x1="12" y1="2" x2="12" y2="5" stroke="white" stroke-width="2"/><line x1="12" y1="19" x2="12" y2="22" stroke="white" stroke-width="2"/><line x1="2" y1="12" x2="5" y2="12" stroke="white" stroke-width="2"/><line x1="19" y1="12" x2="22" y2="12" stroke="white" stroke-width="2"/>':'<path d="M21 12.79A9 9 0 1111.21 3 7 7 0 0021 12.79Z" stroke="white" stroke-width="2" stroke-linecap="round" stroke-linejoin="round" fill="none"/>';}});}
const refreshButton=document.getElementById("refreshDataButton");
if(refreshButton)refreshButton.addEventListener("click",searchAccount);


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