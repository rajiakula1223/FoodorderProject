let cart = [];


// ==========================
// LOAD FOOD ITEMS
// ==========================

function loadFoods() {

    fetch("http://localhost:8080/foodorder/foods")

        .then(response => response.text())

        .then(data => {

            let foodContainer =
                document.getElementById("foodContainer");

            foodContainer.innerHTML = "";

            let foods =
                data.trim().split("\n");

            for (let i = 0; i < foods.length; i++) {

                let parts =
                    foods[i].split(" | ");

                let id =
                    Number(parts[0]);

                let name =
                    parts[1];

                let price =
                    Number(parts[2]);

                foodContainer.innerHTML += `
                    
                    <div class="food">

                        <h3>🍽️ ${name}</h3>

                        <p>₹${price}</p>

                        <button onclick="addToCart(${id}, '${name}', ${price})">
                            Add to Cart
                        </button>

                    </div>
                `;
            }

        })

        .catch(error => {

            console.log(
                "Error loading foods:",
                error
            );

        });
}


// ==========================
// ADD TO CART
// ==========================

function addToCart(id, name, price) {

    let existingItem =
        cart.find(item => item.id === id);

    if (existingItem) {

        existingItem.quantity++;

    } else {

        cart.push({

            id: id,

            name: name,

            price: price,

            quantity: 1

        });

    }

    displayCart();

    alert(
        name + " added to cart!"
    );
}


// ==========================
// DISPLAY CART
// ==========================

function displayCart() {

    let cartItems =
        document.getElementById("cartItems");

    cartItems.innerHTML = "";

    let total = 0;

    for (let i = 0; i < cart.length; i++) {

        let item =
            cart[i];

        let itemTotal =
            item.price * item.quantity;

        total += itemTotal;

        cartItems.innerHTML += `
            
            <div class="cart-item">

                <span>
                    ${item.name}
                </span>

                <span>
                    ₹${item.price}
                </span>

                <button
                    onclick="decreaseQuantity(${i})">

                    −

                </button>

                <span>
                    ${item.quantity}
                </span>

                <button
                    onclick="increaseQuantity(${i})">

                    +

                </button>

                <button
                    onclick="removeItem(${i})">

                    Remove

                </button>

            </div>
        `;
    }

    document.getElementById("total").innerText =
        "Total: ₹" + total;
}


// ==========================
// INCREASE QUANTITY
// ==========================

function increaseQuantity(index) {

    cart[index].quantity++;

    displayCart();
}


// ==========================
// DECREASE QUANTITY
// ==========================

function decreaseQuantity(index) {

    cart[index].quantity--;

    if (cart[index].quantity === 0) {

        cart.splice(index, 1);

    }

    displayCart();
}


// ==========================
// REMOVE ITEM
// ==========================

function removeItem(index) {

    cart.splice(index, 1);

    displayCart();
}


// ==========================
// VIEW CART
// ==========================

function viewCart() {

    document.getElementById("cart")
        .scrollIntoView({

            behavior: "smooth"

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


    // GET DELIVERY DETAILS

    let name =
        document.getElementById("customerName").value;

    let phone =
        document.getElementById("customerPhone").value;

    let address =
        document.getElementById("customerAddress").value;

    let pincode =
        document.getElementById("customerPincode").value;


    // NAME VALIDATION

    if (name.trim() === "") {

        alert(
            "Please enter your name!"
        );

        return;
    }


    // PHONE VALIDATION

    if (phone.trim() === "") {

        alert(
            "Please enter your phone number!"
        );

        return;
    }


    if (!/^\d{10}$/.test(phone)) {

        alert(
            "Phone number must be 10 digits!"
        );

        return;
    }


    // ADDRESS VALIDATION

    if (address.trim() === "") {

        alert(
            "Please enter your address!"
        );

        return;
    }


    // PIN CODE VALIDATION

    if (pincode.trim() === "") {

        alert(
            "Please enter your PIN code!"
        );

        return;
    }


    if (!/^\d{6}$/.test(pincode)) {

        alert(
            "PIN code must be 6 digits!"
        );

        return;
    }


    // CALCULATE TOTAL

    let total = 0;

    for (let i = 0; i < cart.length; i++) {

        total +=
            cart[i].price *
            cart[i].quantity;

    }


    // GET LOGGED-IN USER ID

    let userId =
        localStorage.getItem("userId");


    if (!userId) {

        alert(
            "Please login first!"
        );

        window.location.href =
            "login.html";

        return;
    }


    // CREATE FORM DATA

    let formData =
        new URLSearchParams();


    formData.append(
        "userId",
        userId
    );


    formData.append(
        "totalAmount",
        total
    );


    formData.append(
        "address",
        address
    );


    formData.append(
        "phone",
        phone
    );


    formData.append(
        "pincode",
        pincode
    );


    formData.append(
        "itemCount",
        cart.length
    );


    // ADD CART ITEMS

    for (let i = 0; i < cart.length; i++) {

        formData.append(
            "foodId" + i,
            cart[i].id
        );


        formData.append(
            "quantity" + i,
            cart[i].quantity
        );


        formData.append(
            "price" + i,
            cart[i].price
        );

    }


    // SEND ORDER TO BACKEND

    fetch(
        "http://localhost:8080/foodorder/place-order",
        {

            method: "POST",

            headers: {

                "Content-Type":
                    "application/x-www-form-urlencoded"

            },

            body: formData

        }
    )

    .then(
        response =>
            response.text()
    )

    .then(data => {

        alert(data);


        if (
            data.includes(
                "Order placed successfully!"
            )
        ) {

            cart = [];

            displayCart();


            document.getElementById(
                "customerName"
            ).value = "";


            document.getElementById(
                "customerPhone"
            ).value = "";


            document.getElementById(
                "customerAddress"
            ).value = "";


            document.getElementById(
                "customerPincode"
            ).value = "";

        }

    })

    .catch(error => {

        console.log(
            "Order Error:",
            error
        );

        alert(
            "Order failed!"
        );

    });

}


// ==========================
// VIEW MY ORDERS
// ==========================

function viewOrders() {

    let orderContainer =
        document.getElementById("orderContainer");


    orderContainer.innerHTML =
        "<p>Loading orders...</p>";


    let userId =
        localStorage.getItem("userId");


    if (!userId) {

        orderContainer.innerHTML =
            "<p>Please login first.</p>";

        window.location.href =
            "login.html";

        return;
    }


    fetch(
        "http://localhost:8080/foodorder/order-history?userId="
        + userId
    )

    .then(
        response =>
            response.text()
    )

    .then(data => {


        if (data.trim() === "") {

            orderContainer.innerHTML =
                "<p>No orders found.</p>";

            return;
        }


        if (
            data.includes(
                "ORDER HISTORY ERROR"
            )
        ) {

            orderContainer.innerHTML =
                "<p>Unable to load orders.</p>";

            return;
        }


        let rows =
            data.trim().split("\n");


        let orders = {};


        // GROUP ORDER ITEMS

        for (
            let i = 0;
            i < rows.length;
            i++
        ) {

            let parts =
                rows[i].split(" | ");


            let orderId =
                parts[0];


            let foodName =
                parts[1];


            let quantity =
                parts[2];


            let price =
                parts[3];


            let total =
                parts[4];


            let status =
                parts[5];


            let address =
                parts[6];


            let date =
                parts[7];


            if (!orders[orderId]) {

                orders[orderId] = {

                    total: total,

                    status: status,

                    address: address,

                    date: date,

                    items: []

                };

            }


            orders[orderId].items.push({

                foodName:
                    foodName,

                quantity:
                    quantity,

                price:
                    price

            });

        }


        // DISPLAY ORDERS

        orderContainer.innerHTML = "";


        for (
            let orderId in orders
        ) {

            let order =
                orders[orderId];


            let itemsHTML =
                "";


            for (
                let i = 0;
                i < order.items.length;
                i++
            ) {

                let item =
                    order.items[i];


                itemsHTML += `
                    
                    <div class="order-item">

                        <p>
                            🍽️ ${item.foodName}
                        </p>

                        <p>
                            Quantity:
                            ${item.quantity}
                        </p>

                        <p>
                            Price:
                            ₹${item.price}
                        </p>

                    </div>
                `;

            }


            orderContainer.innerHTML += `
                
                <div class="order">

                    <h3>
                        🧾 Order #${orderId}
                    </h3>

                    ${itemsHTML}

                    <h4>
                        Total: ₹${order.total}
                    </h4>

                    <p>
                        📍 Address:
                        ${order.address}
                    </p>

                    <p>
                        📌 Status:
                        ${order.status}
                    </p>

                    <p>
                        📅 Date:
                        ${order.date}
                    </p>

                    <hr>

                </div>
            `;

        }

    })


    .catch(error => {

        console.log(
            "Order History Error:",
            error
        );

        orderContainer.innerHTML =
            "<p>Unable to load orders.</p>";

    });


    document.getElementById("orders")
        .scrollIntoView({

            behavior: "smooth"

        });

}


// ==========================
// START
// ==========================

loadFoods();