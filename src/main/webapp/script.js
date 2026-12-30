
let cart = [];

// ==========================
// LOAD FOOD ITEMS
// ==========================

function loadFoods() {
    const foodContainer = document.getElementById("foodContainer");

    if (!foodContainer) return;

    fetch("foods")
        .then(response => {
            if (!response.ok) throw new Error("Unable to load foods");
            return response.text();
        })
        .then(data => {
            foodContainer.innerHTML = "";

            if (!data.trim()) {
                foodContainer.innerHTML = "<p>No food items available.</p>";
                return;
            }

            const foods = data.trim().split("\n");

            foods.forEach(food => {
                const parts = food.split(" | ");

                const id = Number(parts[0]);
                const name = parts[1];
                const price = Number(parts[2]);

                if (!id || !name || isNaN(price)) return;

                const foodDiv = document.createElement("div");
                foodDiv.className = "food";

                const heading = document.createElement("h3");
                heading.textContent = "🍽️ " + name;

                const priceText = document.createElement("p");
                priceText.textContent = "₹" + price;

                const button = document.createElement("button");
                button.textContent = "Add to Cart";
                button.addEventListener("click", () => {
                    addToCart(id, name, price);
                });

                foodDiv.append(heading, priceText, button);
                foodContainer.appendChild(foodDiv);
            });
        })
        .catch(error => {
            console.error("Food loading error:", error);
            foodContainer.innerHTML = "<p>Unable to load food items.</p>";
        });
}

// ==========================
// ADD TO CART
// ==========================

function addToCart(id, name, price) {
    const existingItem = cart.find(item => item.id === id);

    if (existingItem) {
        existingItem.quantity++;
    } else {
        cart.push({
            id,
            name,
            price,
            quantity: 1
        });
    }

    displayCart();
    alert(name + " added to cart!");
}

// ==========================
// DISPLAY CART
// ==========================

function displayCart() {
    const cartItems = document.getElementById("cartItems");
    const totalElement = document.getElementById("total");

    if (!cartItems || !totalElement) return;

    cartItems.innerHTML = "";
    let total = 0;

    cart.forEach((item, index) => {
        total += item.price * item.quantity;

        const div = document.createElement("div");
        div.className = "cart-item";

        const name = document.createElement("span");
        name.textContent = item.name;

        const price = document.createElement("span");
        price.textContent = "₹" + item.price;

        const minus = document.createElement("button");
        minus.textContent = "−";
        minus.addEventListener("click", () => decreaseQuantity(index));

        const quantity = document.createElement("span");
        quantity.textContent = item.quantity;

        const plus = document.createElement("button");
        plus.textContent = "+";
        plus.addEventListener("click", () => increaseQuantity(index));

        const remove = document.createElement("button");
        remove.textContent = "Remove";
        remove.addEventListener("click", () => removeItem(index));

        div.append(name, price, minus, quantity, plus, remove);
        cartItems.appendChild(div);
    });

    totalElement.textContent = "Total: ₹" + total;
}

// ==========================
// CART QUANTITY
// ==========================

function increaseQuantity(index) {
    if (!cart[index]) return;
    cart[index].quantity++;
    displayCart();
}

function decreaseQuantity(index) {
    if (!cart[index]) return;

    cart[index].quantity--;

    if (cart[index].quantity <= 0) {
        cart.splice(index, 1);
    }

    displayCart();
}

function removeItem(index) {
    cart.splice(index, 1);
    displayCart();
}

function viewCart() {
    document.getElementById("cart")?.scrollIntoView({
        behavior: "smooth"
    });
}

// ==========================
// USER REGISTRATION
// ==========================

function setupRegistration() {
    const registerForm = document.getElementById("registerForm");

    if (!registerForm) return;

    registerForm.addEventListener("submit", function(event) {
        event.preventDefault();

        const formData = new URLSearchParams();

        ["name", "email", "password", "phone", "pincode", "address"]
            .forEach(field => {
                const element = document.getElementById(field);
                formData.append(field, element.value.trim());
            });

        fetch("register", {
            method: "POST",
            headers: {
                "Content-Type": "application/x-www-form-urlencoded"
            },
            body: formData.toString()
        })
        .then(async response => {
            const data = await response.text();
            if (!response.ok) throw new Error(data || "Registration failed");
            return data;
        })
        .then(data => {
            alert(data);

            if (data.toLowerCase().includes("success")) {
                window.location.href = "login.html";
            }
        })
        .catch(error => {
            console.error("Registration error:", error);
            alert("Registration failed. Please check the server logs.");
        });
    });
}

// ==========================
// PLACE ORDER
// ==========================

function placeOrder() {
    if (cart.length === 0) {
        alert("Cart is empty!");
        return;
    }

    const name = document.getElementById("customerName")?.value.trim();
    const phone = document.getElementById("customerPhone")?.value.trim();
    const address = document.getElementById("customerAddress")?.value.trim();
    const pincode = document.getElementById("customerPincode")?.value.trim();

    if (!name || !phone || !address || !pincode) {
        alert("Please fill all delivery details!");
        return;
    }

    if (!/^\d{10}$/.test(phone)) {
        alert("Phone number must be 10 digits!");
        return;
    }

    if (!/^\d{6}$/.test(pincode)) {
        alert("PIN code must be 6 digits!");
        return;
    }

    const userId = sessionStorage.getItem("userId");

    if (!userId) {
        alert("Please login first!");
        window.location.href = "login.html";
        return;
    }

    const total = cart.reduce(
        (sum, item) => sum + item.price * item.quantity, 0
    );

    const formData = new URLSearchParams();

    formData.append("userId", userId);
    formData.append("totalAmount", total);
    formData.append("address", address);
    formData.append("phone", phone);
    formData.append("pincode", pincode);
    formData.append("itemCount", cart.length);

    cart.forEach((item, index) => {
        formData.append("foodId" + index, item.id);
        formData.append("quantity" + index, item.quantity);
        formData.append("price" + index, item.price);
    });

    fetch("place-order", {
        method: "POST",
        headers: {
            "Content-Type": "application/x-www-form-urlencoded"
        },
        body: formData.toString()
    })
    .then(response => response.text())
    .then(data => {
        alert(data);

        if (data.includes("Order placed successfully!")) {
            cart = [];
            displayCart();

            ["customerName", "customerPhone",
             "customerAddress", "customerPincode"].forEach(id => {
                const element = document.getElementById(id);
                if (element) element.value = "";
            });
        }
    })
    .catch(error => {
        console.error("Order error:", error);
        alert("Order failed!");
    });
}

// ==========================
// VIEW MY ORDERS
// ==========================

function viewOrders() {
    const orderContainer = document.getElementById("orderContainer");

    if (!orderContainer) return;

    const userId = sessionStorage.getItem("userId");

    if (!userId) {
        alert("Please login first!");
        window.location.href = "login.html";
        return;
    }

    orderContainer.innerHTML = "<p>Loading orders...</p>";

    fetch("order-history?userId=" + encodeURIComponent(userId))
        .then(response => response.text())
        .then(data => {
            if (!data.trim()) {
                orderContainer.innerHTML = "<p>No orders found.</p>";
                return;
            }

            if (data.includes("ORDER HISTORY ERROR")) {
                orderContainer.innerHTML = "<p>Unable to load orders.</p>";
                return;
            }

            const orders = {};

            data.trim().split("\n").forEach(row => {
                const parts = row.split(" | ");

                const [orderId, foodName, quantity, price,
                    total, status, address, date] = parts;

                if (!orderId || !foodName) return;

                if (!orders[orderId]) {
                    orders[orderId] = {
                        total,
                        status,
                        address,
                        date,
                        items: []
                    };
                }

                orders[orderId].items.push({
                    foodName,
                    quantity,
                    price
                });
            });

            orderContainer.innerHTML = "";

            Object.entries(orders).forEach(([orderId, order]) => {
                const div = document.createElement("div");
                div.className = "order";

                const heading = document.createElement("h3");
                heading.textContent = "🧾 Order #" + orderId;
                div.appendChild(heading);

                order.items.forEach(item => {
                    const p = document.createElement("p");
                    p.textContent =
                        "🍽️ " + item.foodName +
                        " | Quantity: " + item.quantity +
                        " | Price: ₹" + item.price;
                    div.appendChild(p);
                });

                const details = document.createElement("p");
                details.textContent =
                    "Total: ₹" + order.total +
                    " | Address: " + order.address +
                    " | Status: " + order.status +
                    " | Date: " + order.date;

                div.appendChild(details);
                orderContainer.appendChild(div);
            });
        })
        .catch(error => {
            console.error("Order history error:", error);
            orderContainer.innerHTML = "<p>Unable to load orders.</p>";
        });

    document.getElementById("orders")?.scrollIntoView({
        behavior: "smooth"
    });
}

// ==========================
// START APPLICATION
// ==========================

document.addEventListener("DOMContentLoaded", function() {
    setupRegistration();

    if (document.getElementById("foodContainer")) {
        loadFoods();
    }

    if (document.getElementById("cartItems")) {
        displayCart();
    }
});
