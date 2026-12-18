"use strict";

const sectionButtons = document.querySelectorAll("[data-admin-section]");
const sectionNavItems = document.querySelectorAll(
    ".admin-nav-item[data-admin-section]"
);
const adminSections = document.querySelectorAll(".admin-section");
const pageTitle = document.getElementById("adminPageTitle");
const sidebar = document.getElementById("adminSidebar");
const sidebarToggle = document.getElementById("adminSidebarToggle");
const mobileMenu = document.getElementById("adminMobileMenu");
const sidebarOverlay = document.getElementById("adminSidebarOverlay");
const themeToggle = document.getElementById("adminThemeToggle");
const infoDialog = document.getElementById("adminInfoDialog");
const infoEyebrow = document.getElementById("adminInfoEyebrow");
const infoTitle = document.getElementById("adminInfoTitle");
const infoMessage = document.getElementById("adminInfoMessage");

const sectionTitles = {
    overview: "Overview",
    "account-requests": "Account Requests",
    "void-payments": "Void Payments",
    "account-changes": "Account Changes",
    appointments: "Appointments",
    "activity-history": "Activity History",
    "registration-requests": "Registration Requests"
};

const infoContent = {
    help: {
        eyebrow: "HELP & SUPPORT",
        title: "Need help?",
        message: "For help with QA account requests, contact your organization's designated support channel."
    },
    about: {
        eyebrow: "PROD DATA",
        title: "Admin Console",
        message: "This workspace is the administrative interface for QA account requests. Request storage and administrator authentication are not connected yet."
    }
};

function closeMobileSidebar() {
    document.body.classList.remove("admin-mobile-open");
    sidebarOverlay.hidden = true;
    mobileMenu.setAttribute("aria-expanded", "false");
    mobileMenu.setAttribute("aria-label", "Open navigation");
}

sectionButtons.forEach((button) => {
    button.addEventListener("click", () => {
        const selectedSection = button.dataset.adminSection;
        const targetSection = document.getElementById(
            `section-${selectedSection}`
        );

        if (!targetSection || !sectionTitles[selectedSection]) {
            return;
        }

        adminSections.forEach((section) => {
            section.hidden = section !== targetSection;
        });

        sectionNavItems.forEach((sectionButton) => {
            const isActive = sectionButton === button;
            sectionButton.classList.toggle("is-active", isActive);

            if (isActive) {
                sectionButton.setAttribute("aria-current", "page");
            } else {
                sectionButton.removeAttribute("aria-current");
            }
        });

        if (button.classList.contains("admin-type-card")) {
            sectionNavItems.forEach((sectionButton) => {
                const isActive =
                    sectionButton.dataset.adminSection === selectedSection;
                sectionButton.classList.toggle("is-active", isActive);

                if (isActive) {
                    sectionButton.setAttribute("aria-current", "page");
                } else {
                    sectionButton.removeAttribute("aria-current");
                }
            });
        }

        pageTitle.textContent = sectionTitles[selectedSection];
        document.title = `${sectionTitles[selectedSection]} | Admin Dashboard`;
        closeMobileSidebar();
        window.scrollTo({ top: 0, behavior: "smooth" });
    });
});

sidebarToggle.addEventListener("click", () => {
    const isCollapsed = document.body.classList.toggle(
        "admin-sidebar-collapsed"
    );
    sidebarToggle.setAttribute("aria-expanded", String(!isCollapsed));
    sidebarToggle.setAttribute(
        "aria-label",
        isCollapsed ? "Expand sidebar" : "Collapse sidebar"
    );
});

mobileMenu.addEventListener("click", () => {
    const isOpen = document.body.classList.toggle("admin-mobile-open");
    sidebarOverlay.hidden = !isOpen;
    mobileMenu.setAttribute("aria-expanded", String(isOpen));
    mobileMenu.setAttribute(
        "aria-label",
        isOpen ? "Close navigation" : "Open navigation"
    );

    if (isOpen) {
        sidebar.focus();
    }
});

sidebarOverlay.addEventListener("click", closeMobileSidebar);

themeToggle.addEventListener("click", () => {
    const isLight = document.body.dataset.theme !== "light";
    document.body.dataset.theme = isLight ? "light" : "dark";
    themeToggle.setAttribute("aria-pressed", String(isLight));
    themeToggle.setAttribute(
        "aria-label",
        isLight ? "Switch to dark mode" : "Switch to light mode"
    );
    themeToggle.querySelector("span").textContent = isLight
        ? "Dark mode"
        : "Light mode";

    const themeIcon = themeToggle.querySelector("i");
    themeIcon.classList.toggle("fa-sun", !isLight);
    themeIcon.classList.toggle("fa-moon", isLight);
});

document.querySelectorAll("[data-open-info]").forEach((button) => {
    button.addEventListener("click", () => {
        const content = infoContent[button.dataset.openInfo];

        if (!content) {
            return;
        }

        infoEyebrow.textContent = content.eyebrow;
        infoTitle.textContent = content.title;
        infoMessage.textContent = content.message;
        infoDialog.showModal();
    });
});

infoDialog.addEventListener("click", (event) => {
    if (event.target === infoDialog) {
        infoDialog.close();
    }
});

window.addEventListener("resize", () => {
    if (window.innerWidth > 850) {
        closeMobileSidebar();
    }
});
