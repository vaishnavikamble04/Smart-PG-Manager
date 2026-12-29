const API_URL = "http://localhost:8080/api";

/* =========================================================
   PERFORMANCE SETTINGS
   ========================================================= */

// Small cache only for GET requests made through this app.js.
// This prevents the same information from being requested
// repeatedly within a short period.

const API_CACHE = new Map();

const API_CACHE_TIME = 5000; // 5 seconds

/* =========================================================
   HELPER: READ API RESPONSE
   ========================================================= */

async function readResponse(response) {
  const text = await response.text();

  if (!text) {
    return null;
  }

  try {
    return JSON.parse(text);
  } catch {
    return text;
  }
}

/* =========================================================
   HELPER: FAST GET REQUEST
   ========================================================= */

async function fastGet(url, options = {}) {
  const cacheKey = url;

  const now = Date.now();

  /*
   * Check short-term cache.
   */
  if (!options.noCache) {
    const cached = API_CACHE.get(cacheKey);

    if (cached) {
      const cacheAge = now - cached.time;

      if (cacheAge < API_CACHE_TIME) {
        return cached.data;
      }

      API_CACHE.delete(cacheKey);
    }
  }

  /*
   * Make API request.
   */
  const response = await fetch(url, {
    method: "GET",

    headers: {
      Accept: "application/json",
      ...(options.headers || {}),
    },

    cache: "no-store",
  });

  const data = await readResponse(response);

  if (!response.ok) {
    throw new Error(
      typeof data === "string"
        ? data
        : data?.message || "Unable to load information.",
    );
  }

  /*
   * Store successful response
   * in short-term cache.
   */
  if (!options.noCache) {
    API_CACHE.set(cacheKey, {
      data: data,
      time: now,
    });
  }

  return data;
}

/* =========================================================
   HELPER: CLEAR API CACHE
   ========================================================= */

function clearApiCache() {
  API_CACHE.clear();
}

/* =========================================================
   OWNER REGISTRATION
   ========================================================= */

const registerForm = document.getElementById("registerForm");

if (registerForm) {
  registerForm.addEventListener("submit", async function (event) {
    event.preventDefault();

    const owner = {
      name: document.getElementById("name").value.trim(),

      email: document.getElementById("email").value.trim().toLowerCase(),

      phone: document.getElementById("phone").value.trim(),

      password: document.getElementById("password").value,
    };

    const message = document.getElementById("registerMessage");

    try {
      const response = await fetch(`${API_URL}/owners/register`, {
        method: "POST",

        headers: {
          "Content-Type": "application/json",
        },

        body: JSON.stringify(owner),
      });

      const data = await readResponse(response);

      if (!response.ok) {
        message.textContent =
          typeof data === "string"
            ? data
            : data?.message || "Owner registration failed.";

        message.style.color = "red";

        return;
      }

      /*
       * Clear cached data after
       * registration.
       */
      clearApiCache();

      message.textContent = "Owner account created successfully!";

      message.style.color = "green";

      registerForm.reset();

      setTimeout(function () {
        window.location.href = "login.html";
      }, 1000);
    } catch (error) {
      console.error("Owner registration error:", error);

      message.textContent =
        "Cannot connect to server. Make sure Spring Boot is running.";

      message.style.color = "red";
    }
  });
}

/* =========================================================
   OWNER LOGIN
   ========================================================= */

const loginForm = document.getElementById("loginForm");

if (loginForm) {
  loginForm.addEventListener("submit", async function (event) {
    event.preventDefault();

    const loginData = {
      email: document.getElementById("loginEmail").value.trim().toLowerCase(),

      password: document.getElementById("loginPassword").value,
    };

    const message = document.getElementById("loginMessage");

    try {
      const response = await fetch(`${API_URL}/owners/login`, {
        method: "POST",

        headers: {
          "Content-Type": "application/json",
        },

        body: JSON.stringify(loginData),
      });

      const data = await readResponse(response);

      if (!response.ok) {
        message.textContent =
          typeof data === "string"
            ? data
            : data?.message || "Invalid email or password.";

        message.style.color = "red";

        return;
      }

      if (!data || !data.id) {
        message.textContent =
          "Login successful, but owner ID was not returned.";

        message.style.color = "red";

        return;
      }

      const ownerData = {
        id: data.id,

        name: data.name,

        email: data.email,

        phone: data.phone,
      };

      localStorage.removeItem("owner");

      localStorage.setItem("owner", JSON.stringify(ownerData));

      localStorage.setItem("ownerId", String(data.id));

      /*
       * Clear any old API cache
       * before entering dashboard.
       */
      clearApiCache();

      window.location.href = "owner/dashboard.html";
    } catch (error) {
      console.error("Owner login error:", error);

      message.textContent = "Cannot connect to server.";

      message.style.color = "red";
    }
  });
}

/* =========================================================
   TENANT REGISTRATION
   ========================================================= */

const tenantRegisterForm = document.getElementById("tenantRegisterForm");

if (tenantRegisterForm) {
  tenantRegisterForm.addEventListener("submit", async function (event) {
    event.preventDefault();

    const message = document.getElementById("registerMessage");

    const button = document.querySelector(".register-btn");

    const tenant = {
      name: document.getElementById("tenantName").value.trim(),

      email: document.getElementById("tenantEmail").value.trim().toLowerCase(),

      phone: document.getElementById("tenantPhone").value.trim(),

      address: document.getElementById("tenantAddress").value.trim(),

      idProof: document.getElementById("tenantIdProof").value.trim(),

      password: document.getElementById("tenantPassword").value,
    };

    if (!tenant.name) {
      message.textContent = "Please enter your name.";

      message.style.color = "red";

      return;
    }

    if (!tenant.email) {
      message.textContent = "Please enter your email.";

      message.style.color = "red";

      return;
    }

    if (!tenant.phone) {
      message.textContent = "Please enter your phone number.";

      message.style.color = "red";

      return;
    }

    if (!tenant.password) {
      message.textContent = "Please enter a password.";

      message.style.color = "red";

      return;
    }

    message.textContent = "Creating tenant account...";

    message.style.color = "#0891b2";

    if (button) {
      button.disabled = true;
    }

    try {
      const response = await fetch(`${API_URL}/tenants/register`, {
        method: "POST",

        headers: {
          "Content-Type": "application/json",
        },

        body: JSON.stringify(tenant),
      });

      const data = await readResponse(response);

      if (!response.ok) {
        throw new Error(
          typeof data === "string"
            ? data
            : data?.message || "Tenant registration failed.",
        );
      }

      if (!data || !data.id) {
        throw new Error(
          "Tenant was registered but tenant ID was not returned.",
        );
      }

      const tenantData = {
        id: data.id,

        name: data.name,

        email: data.email,

        phone: data.phone,

        address: data.address,

        idProof: data.idProof,

        policeVerified: data.policeVerified,

        joinRequestStatus: data.joinRequestStatus,
      };

      localStorage.setItem("tenant", JSON.stringify(tenantData));

      localStorage.setItem("tenantId", String(data.id));

      /*
       * Clear cache because a new
       * tenant has been created.
       */
      clearApiCache();

      message.textContent = "Tenant account created successfully!";

      message.style.color = "#16a34a";

      tenantRegisterForm.reset();

      setTimeout(function () {
        window.location.href = "login.html";
      }, 1000);
    } catch (error) {
      console.error("Tenant registration error:", error);

      message.textContent = error.message || "Unable to create tenant account.";

      message.style.color = "#dc2626";
    } finally {
      if (button) {
        button.disabled = false;
      }
    }
  });
}

/* =========================================================
   TENANT LOGIN
   ========================================================= */

const tenantLoginForm = document.getElementById("tenantLoginForm");

if (tenantLoginForm) {
  tenantLoginForm.addEventListener("submit", async function (event) {
    event.preventDefault();

    const email = document
      .getElementById("tenantLoginEmail")
      .value.trim()
      .toLowerCase();

    const password = document.getElementById("tenantLoginPassword").value;

    const message = document.getElementById("tenantLoginMessage");

    message.textContent = "Logging in...";

    message.style.color = "#0891b2";

    try {
      const response = await fetch(`${API_URL}/tenants/login`, {
        method: "POST",

        headers: {
          "Content-Type": "application/json",
        },

        body: JSON.stringify({
          email: email,
          password: password,
        }),
      });

      const data = await readResponse(response);

      if (!response.ok) {
        message.textContent =
          typeof data === "string"
            ? data
            : data?.message || "Invalid email or password.";

        message.style.color = "#dc2626";

        return;
      }

      if (!data || !data.id) {
        message.textContent =
          "Login successful, but tenant ID was not returned.";

        message.style.color = "#dc2626";

        return;
      }

      /*
       * Get owner ID.
       */

      let ownerId = null;

      if (data.ownerId) {
        ownerId = Number(data.ownerId);
      } else if (data.owner && data.owner.id) {
        ownerId = Number(data.owner.id);
      }

      /*
       * Get property ID.
       */

      let propertyId = null;

      if (data.propertyId) {
        propertyId = Number(data.propertyId);
      } else if (data.property && data.property.id) {
        propertyId = Number(data.property.id);
      }

      const tenantData = {
        id: data.id,

        name: data.name,

        email: data.email,

        phone: data.phone,

        address: data.address,

        idProof: data.idProof,

        policeVerified: data.policeVerified,

        joinRequestStatus: data.joinRequestStatus,

        ownerId: ownerId,

        propertyId: propertyId,
      };

      /*
       * Clear previous login data.
       */

      localStorage.removeItem("tenant");

      localStorage.setItem("tenant", JSON.stringify(tenantData));

      localStorage.setItem("tenantId", String(data.id));

      if (ownerId) {
        localStorage.setItem("tenantOwnerId", String(ownerId));
      } else {
        localStorage.removeItem("tenantOwnerId");
      }

      if (propertyId) {
        localStorage.setItem("tenantPropertyId", String(propertyId));
      } else {
        localStorage.removeItem("tenantPropertyId");
      }

      /*
       * Clear old cached information.
       */
      clearApiCache();

      console.log("Tenant login successful:", tenantData);

      message.textContent = "Login successful! Redirecting...";

      message.style.color = "#16a34a";

      setTimeout(function () {
        window.location.href = "dashboard.html";
      }, 500);
    } catch (error) {
      console.error("Tenant login error:", error);

      message.textContent = "Cannot connect to server.";

      message.style.color = "#dc2626";
    }
  });
}

/* =========================================================
   GET OWNER
   ========================================================= */

function getOwner() {
  try {
    const owner = localStorage.getItem("owner");

    return owner ? JSON.parse(owner) : null;
  } catch (error) {
    console.error("Error reading owner data:", error);

    return null;
  }
}

/* =========================================================
   GET OWNER ID
   ========================================================= */

function getOwnerId() {
  const ownerId = localStorage.getItem("ownerId");

  if (ownerId) {
    return Number(ownerId);
  }

  const owner = getOwner();

  if (owner && owner.id) {
    return Number(owner.id);
  }

  return null;
}

/* =========================================================
   GET TENANT
   ========================================================= */

function getTenant() {
  try {
    const tenant = localStorage.getItem("tenant");

    return tenant ? JSON.parse(tenant) : null;
  } catch (error) {
    console.error("Error reading tenant data:", error);

    return null;
  }
}

/* =========================================================
   GET TENANT ID
   ========================================================= */

function getTenantId() {
  const tenantId = localStorage.getItem("tenantId");

  if (tenantId) {
    return Number(tenantId);
  }

  const tenant = getTenant();

  if (tenant && tenant.id) {
    return Number(tenant.id);
  }

  return null;
}

/* =========================================================
   GET TENANT OWNER ID
   ========================================================= */

function getTenantOwnerId() {
  const storedOwnerId = localStorage.getItem("tenantOwnerId");

  if (storedOwnerId) {
    return Number(storedOwnerId);
  }

  const tenant = getTenant();

  if (!tenant) {
    return null;
  }

  if (tenant.ownerId) {
    return Number(tenant.ownerId);
  }

  return null;
}

/* =========================================================
   GET TENANT PROPERTY ID
   ========================================================= */

function getTenantPropertyId() {
  const storedPropertyId = localStorage.getItem("tenantPropertyId");

  if (storedPropertyId) {
    return Number(storedPropertyId);
  }

  const tenant = getTenant();

  if (!tenant) {
    return null;
  }

  if (tenant.propertyId) {
    return Number(tenant.propertyId);
  }

  return null;
}

/* =========================================================
   LOAD COMPLETE TENANT DETAILS
   ========================================================= */

/*
 * This is the important performance change.
 *
 * Tenant pages can use this function when
 * they need the latest tenant information.
 *
 * The same request is not repeated again
 * within 5 seconds.
 *
 * After 5 seconds the backend is checked again,
 * so information does not remain permanently old.
 */

async function getTenantDetails() {
  const tenantId = getTenantId();

  if (!tenantId) {
    throw new Error("Tenant login information not found.");
  }

  const url = `${API_URL}/tenants/${tenantId}`;

  return await fastGet(url);
}

/* =========================================================
   FORCE REFRESH TENANT DETAILS
   ========================================================= */

/*
 * Use this function when a page needs
 * absolutely fresh tenant information.
 *
 * Example:
 *
 * const tenant = await refreshTenantDetails();
 */

async function refreshTenantDetails() {
  const tenantId = getTenantId();

  if (!tenantId) {
    throw new Error("Tenant login information not found.");
  }

  const url = `${API_URL}/tenants/${tenantId}`;

  return await fastGet(url, {
    noCache: true,
  });
}

/* =========================================================
   CLEAR TENANT CACHE
   ========================================================= */

function clearTenantCache() {
  const tenantId = getTenantId();

  if (!tenantId) {
    return;
  }

  API_CACHE.delete(`${API_URL}/tenants/${tenantId}`);
}

/* =========================================================
   CLEAR TENANT LOGIN
   ========================================================= */

function logoutTenant() {
  localStorage.removeItem("tenant");

  localStorage.removeItem("tenantId");

  localStorage.removeItem("tenantOwnerId");

  localStorage.removeItem("tenantPropertyId");

  clearApiCache();

  window.location.href = "../login.html";
}

/* =========================================================
   CLEAR OWNER LOGIN
   ========================================================= */

function logoutOwner() {
  localStorage.removeItem("owner");

  localStorage.removeItem("ownerId");

  clearApiCache();

  window.location.href = "../login.html";
}
