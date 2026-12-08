
const API = "/api";

let treeData = [];
let currentForm = {};

const formDialog = document.getElementById("formDialog");
const elementForm = document.getElementById("elementForm");

const resourceNames = {
    restaurant: "restaurants",
    menu: "menus",
    category: "categories",
    dish: "dishes"
};

function escapeHtml(value) {
    return String(value ?? "")
        .replaceAll("&", "&amp;")
        .replaceAll("<", "&lt;")
        .replaceAll(">", "&gt;")
        .replaceAll('"', "&quot;")
        .replaceAll("'", "&#39;");
}

function formatPrice(value) {
    return Number(value || 0).toFixed(2) + " RON";
}

async function request(url, method = "GET", data = null) {

    const options = {
        method: method,
        headers: {
            "Content-Type": "application/json"
        }
    };

    if (data !== null) {
        options.body = JSON.stringify(data);
    }

    const response = await fetch(API + url, options);

    if (!response.ok) {
        throw new Error("Request failed: " + response.status);
    }

    if (response.status === 204) {
        return null;
    }

    return response.json();
}

function showMessage(message, error = false) {

    const element = document.getElementById("message");

    element.textContent = message;
    element.className = error ? "error" : "";
}

async function loadData() {

    try {
        const [tree, summary] = await Promise.all([
            request("/tree"),
            request("/summary")
        ]);

        treeData = tree;

        renderTree();
        renderSummary(summary);

    } catch (error) {
        showMessage(error.message, true);
    }
}

function renderSummary(summary) {

    const cards = [
        ["Restaurants", summary.totalRestaurants],
        ["Menus", summary.totalMenus],
        ["Categories", summary.totalCategories],
        ["Dishes", summary.totalDishes],
        ["Available dishes", summary.availableDishes],
        ["Unavailable dishes", summary.unavailableDishes],
        ["Average price", formatPrice(summary.averagePrice)],
        ["Minimum price", formatPrice(summary.minPrice)],
        ["Maximum price", formatPrice(summary.maxPrice)],
        ["Average calories",
            Number(summary.averageCalories).toFixed(1) + " kcal"],
        ["Average preparation",
            Number(summary.averagePreparationTime).toFixed(1) + " min"]
    ];

    document.getElementById("summary").innerHTML =
        cards.map(([label, value]) => `
            <div class="summary-card">
                <span>${label}</span>
                <strong>${value}</strong>
            </div>
        `).join("");
}

function renderTree() {

    const tree = document.getElementById("tree");

    if (treeData.length === 0) {
        tree.innerHTML = `
            <p class="empty">
                No restaurants yet. Add your first restaurant.
            </p>
        `;
        return;
    }

    tree.innerHTML = treeData
        .map(renderRestaurant)
        .join("");
}

function renderRestaurant(restaurant) {

    return `
        <div class="restaurant">

            <div class="node-header">
                <h3>${escapeHtml(restaurant.name)}</h3>

                <div class="actions">

                    <button onclick="openForm('menu', ${restaurant.id})">
                        + Menu
                    </button>

                    <button class="edit"
                        onclick="editElement('restaurant', ${restaurant.id})">
                        Edit
                    </button>

                    <button class="delete"
                        onclick="deleteElement('restaurant', ${restaurant.id})">
                        Delete
                    </button>

                </div>
            </div>

            <p>${escapeHtml(restaurant.address)}</p>

            ${restaurant.menus.length === 0
                ? '<p class="empty">No menus</p>'
                : restaurant.menus.map(renderMenu).join("")}

        </div>
    `;
}

function renderMenu(menu) {

    return `
        <div class="menu">

            <div class="node-header">

                <h3>${escapeHtml(menu.name)}</h3>

                <div class="actions">

                    <button onclick="openForm('category', ${menu.id})">
                        + Category
                    </button>

                    <button class="edit"
                        onclick="editElement('menu', ${menu.id})">
                        Edit
                    </button>

                    <button class="delete"
                        onclick="deleteElement('menu', ${menu.id})">
                        Delete
                    </button>

                </div>
            </div>

            ${menu.categories.length === 0
                ? '<p class="empty">No categories</p>'
                : menu.categories.map(renderCategory).join("")}

        </div>
    `;
}

function renderCategory(category) {

    return `
        <div class="category">

            <div class="node-header">

                <h4>${escapeHtml(category.name)}</h4>

                <div class="actions">

                    <button onclick="openForm('dish', ${category.id})">
                        + Dish
                    </button>

                    <button class="edit"
                        onclick="editElement('category', ${category.id})">
                        Edit
                    </button>

                    <button class="delete"
                        onclick="deleteElement('category', ${category.id})">
                        Delete
                    </button>

                </div>

            </div>

            ${category.dishes.length === 0
                ? '<p class="empty">No dishes</p>'
                : category.dishes.map(renderDish).join("")}

        </div>
    `;
}

function renderDish(dish) {

    return `
        <div class="dish">

            <div class="node-header">

                <h4>${escapeHtml(dish.name)}</h4>

                <span class="price">
                    ${formatPrice(dish.price)}
                </span>

            </div>

            <p>${escapeHtml(dish.description)}</p>

            <p>
                Ingredients: ${escapeHtml(dish.ingredients)}
            </p>

            <p>
                ${dish.calories} kcal |
                ${dish.preparationTime} minutes
            </p>

            <div class="node-header">

                <span class="${dish.available
                    ? 'available'
                    : 'unavailable'}">

                    ${dish.available
                        ? "Available"
                        : "Unavailable"}

                </span>

                <div class="actions">

                    <button class="edit"
                        onclick="editElement('dish', ${dish.id})">
                        Edit
                    </button>

                    <button class="delete"
                        onclick="deleteElement('dish', ${dish.id})">
                        Delete
                    </button>

                </div>

            </div>

        </div>
    `;
}

function openForm(type, parentId = null, data = null) {

    currentForm = {
        type: type,
        parentId: parentId,
        id: data ? data.id : null
    };

    document.getElementById("formTitle").textContent =
        (data ? "Edit " : "Add ") + type;

    let fields = `
        <label for="name">Name</label>
        <input id="name" name="name"
               value="${escapeHtml(data?.name)}"
               required maxlength="255">
    `;

    if (type === "restaurant") {

        fields += `
            <label for="address">Address</label>
            <input id="address" name="address"
                   value="${escapeHtml(data?.address)}"
                   required maxlength="255">
        `;
    }

    if (type === "dish") {

        fields += `
            <label for="description">Description</label>
            <textarea id="description"
                      name="description"
                      maxlength="255">${escapeHtml(data?.description)}</textarea>

            <label for="price">Price (RON)</label>
            <input id="price" name="price"
                   type="number" min="0.01"
                   step="0.01"
                   value="${data?.price ?? ""}"
                   required>

            <label for="ingredients">Ingredients</label>
            <textarea id="ingredients"
                      name="ingredients"
                      maxlength="255">${escapeHtml(data?.ingredients)}</textarea>

            <label for="calories">Calories</label>
            <input id="calories" name="calories"
                   type="number" min="0" step="1"
                   value="${data?.calories ?? 0}"
                   required>

            <label for="preparationTime">
                Preparation time (minutes)
            </label>
            <input id="preparationTime"
                   name="preparationTime"
                   type="number" min="0" step="1"
                   value="${data?.preparationTime ?? 0}"
                   required>

            <label>
                <input type="checkbox" name="available"
                       ${data?.available !== false ? "checked" : ""}>
                Available
            </label>
        `;
    }

    document.getElementById("formFields").innerHTML =
        fields;

    formDialog.showModal();
}

function closeForm() {
    formDialog.close();
}

function findElement(type, id) {

    for (const restaurant of treeData) {

        if (type === "restaurant" && restaurant.id === id) {
            return restaurant;
        }

        for (const menu of restaurant.menus) {

            if (type === "menu" && menu.id === id) {
                return menu;
            }

            for (const category of menu.categories) {

                if (type === "category" && category.id === id) {
                    return category;
                }

                for (const dish of category.dishes) {

                    if (type === "dish" && dish.id === id) {
                        return dish;
                    }
                }
            }
        }
    }

    return null;
}

function editElement(type, id) {

    const element = findElement(type, id);

    if (element) {
        openForm(type, null, element);
    }
}

elementForm.addEventListener("submit", async event => {

    event.preventDefault();

    const formData = new FormData(elementForm);

    const data = Object.fromEntries(formData.entries());

    const {type, parentId, id} = currentForm;

    if (type === "dish") {

        data.price = Number(data.price);
        data.calories = Number(data.calories);
        data.preparationTime = Number(data.preparationTime);
        data.available = formData.has("available");
    }

    let url;
    let method;

    if (id !== null) {

        method = "PUT";

        url = `/${resourceNames[type]}/${id}`;

    } else {

        method = "POST";

        switch (type) {

            case "restaurant":
                url = "/restaurants";
                break;

            case "menu":
                url = `/restaurants/${parentId}/menus`;
                break;

            case "category":
                url = `/menus/${parentId}/categories`;
                break;

            case "dish":
                url = `/categories/${parentId}/dishes`;
                break;
        }
    }

    const saveButton = elementForm.querySelector(
        'button[type="submit"]'
    );

    saveButton.disabled = true;

    try {

        await request(url, method, data);

        closeForm();

        showMessage("Element saved successfully.");

        await loadData();

    } catch (error) {

        alert(error.message);

    } finally {

        saveButton.disabled = false;
    }
});

async function deleteElement(type, id) {

    const message = type === "dish"
        ? "Delete this dish?"
        : "Delete this " + type +
          " and all elements inside it?";

    if (!confirm(message)) {
        return;
    }

    try {

        await request(
            `/${resourceNames[type]}/${id}`,
            "DELETE"
        );

        showMessage("Element deleted successfully.");

        await loadData();

    } catch (error) {

        showMessage(error.message, true);
    }
}

loadData();
