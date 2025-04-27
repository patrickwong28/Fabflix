function handleShoppingCartResult(resultData) {
    const shoppingCartBodyElement = jQuery("#shopping_cart_table_body");
    const moviePrice = 9.99;
    let total = 0;
    shoppingCartBodyElement.empty();

    for (let i = 0; i < resultData.length; i++) {

        let rowHTML = "";
        let movieTitle = resultData[i]["title"];
        let movieId = resultData[i]["movieId"];
        let movieQuantity = resultData[i]["count"];
        let price = moviePrice * movieQuantity;
        total += price;

        rowHTML += "<tr>";
        rowHTML += "<th>" + movieTitle + "</th>";
        rowHTML += "<th>" + moviePrice.toFixed(2) + "</th>";
        rowHTML += "<th>" + price.toFixed(2) + "</th>";

        // add subtract delete buttons
        rowHTML += "<th>";
        rowHTML += `<div class="d-flex align-items-center">`;
        rowHTML += `<button class="btn btn-primary btn-sm decrease-btn" data-movie-id="${movieId}" data-movie-title="${movieTitle}">-</button>`;
        rowHTML += `<span class="mx-2">${movieQuantity}</span>`;
        rowHTML += `<button class="btn btn-primary btn-sm increase-btn" data-movie-id="${movieId}" data-movie-title="${movieTitle}">+</button>`;
        rowHTML += `</div>`;
        rowHTML += "</th>";

        rowHTML += "<th>" + `<button class="btn btn-danger btn-sm delete-btn" data-movie-id="${movieId}" data-movie-title="${movieTitle}">Delete</button>` + "</th>";
        rowHTML += "</tr>";

        shoppingCartBodyElement.append(rowHTML);
    }
    jQuery("#total_price").text("Total: $" + total.toFixed(2));
}

function updateCartDisplay() {
    jQuery.ajax({
        url: "api/cart",
        method: "GET",
        dataType: "json",
        success: (resultData) => handleShoppingCartResult(resultData),
    });
}


jQuery(document).ready(function() {
    updateCartDisplay();

    jQuery("#shopping_cart_table_body").off("click", ".decrease-btn").on("click", ".decrease-btn", function(e) {
        e.preventDefault();
        const button = jQuery(this);
        const movieId = button.data("movie-id");
        const movieTitle = button.data("movie-title");

        button.prop("disabled", true);
        removeFromCart(movieId, movieTitle);
        setTimeout(() => {
            button.prop("disabled", false);
            updateCartDisplay();
        }, 50);
    });

    jQuery("#shopping_cart_table_body").off("click", ".increase-btn").on("click", ".increase-btn", function(e) {
        e.preventDefault();
        const button = jQuery(this);
        const movieId = button.data("movie-id");
        const movieTitle = button.data("movie-title");

        button.prop("disabled", true);
        addToCart(movieId, movieTitle);
        setTimeout(() => {
            button.prop("disabled", false);
            updateCartDisplay();
        }, 50);
    });

    jQuery("#shopping_cart_table_body").off("click", ".delete-btn").on("click", ".delete-btn", function(e) {
        e.preventDefault();
        const button = jQuery(this);
        const movieId = button.data("movie-id");
        const movieTitle = button.data("movie-title");

        button.prop("disabled", true);
        deleteFromCart(movieId, movieTitle);
        setTimeout(() => {
            button.prop("disabled", false);
            updateCartDisplay();
        }, 50);
    });
});