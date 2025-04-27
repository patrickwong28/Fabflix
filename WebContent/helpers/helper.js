/**
 * Retrieve parameter from request URL, matching by parameter name
 * @param target String
 * @returns {*}
 */
function getParameterByName(target) {
    // Get request URL
    let url = window.location.href;
    // Encode target parameter name to url encoding
    target = target.replace(/[\[\]]/g, "\\$&");

    // Ues regular expression to find matched parameter value
    let regex = new RegExp("[?&]" + target + "(=([^&#]*)|&|#|$)"),
        results = regex.exec(url);
    if (!results) return null;
    if (!results[2]) return '';

    // Return the decoded parameter value
    return decodeURIComponent(results[2].replace(/\+/g, " "));
}

function saveCurrentPage() {
    sessionStorage.setItem("previousPage", window.location.href);
}

function populateTable(resultData, tableElement, pageSize) {
    let movies = resultData["movies"];

    for (let i = 0; i < Math.min(pageSize, movies.length); i++) {
        let rowHTML = "";
        let movieId = movies[i]["movieId"];
        let movieTitle = movies[i]["movieTitle"];

        const moviePath = "single-movie.html?id=";

        rowHTML += "<tr>";
        rowHTML += "<th>" + `<a href="${moviePath + movieId}" onclick="saveCurrentPage()">${movieTitle}</a>` + "</th>";
        rowHTML += "<th>" + movies[i]["movieYear"] + "</th>";
        rowHTML += "<th>" + movies[i]["movieDirector"] + "</th>";

        let movieGenres = movies[i]["movieGenres"];
        let genreString = "";
        for (let i = 0; i < Math.min(3, movieGenres.length); i++) {
            const genre = movieGenres[i];
            genreString += `<a href="browse.html?genre=${genre}&movieCount=10&sort=RatingDescTitleAsc&page=1">${genre}</a>, `;
        }

        // remove the trailing ", "
        if (movieGenres.length > 0) {
            genreString = genreString.substring(0, genreString.length - 2);
        }

        rowHTML += "<th>" + genreString + "</th>";








        // appending stars (cap 3)
        let movieStars = movies[i]["movieStars"];

        let starString = "";
        for (let i = 0; i < Math.min(3, movieStars.length); i++) {
            const starName = movieStars[i]["starName"];
            const starId = movieStars[i]["starId"];
            starString += `<a href="single-star.html?id=${starId}" onclick="saveCurrentPage()">${starName}</a>, `;
        }

        // remove the trailing ", "
        if (movieStars.length > 0) {
            starString = starString.substring(0, starString.length - 2);
        }

        rowHTML += "<th>" + starString + "</th>";
        rowHTML += "<th>" + movies[i]["movieRating"] + "</th>";
        rowHTML += `<th><button class="btn btn-success add-to-cart-btn" data-movie-id="${movieId}" data-movie-title="${movieTitle}">Add to Cart</button></th>`;
        rowHTML += "</tr>";

        tableElement.append(rowHTML);
    }
}

function createAddToCartEventListeners(tableBodyElement) {
    tableBodyElement.off("click", ".add-to-cart-btn").on("click", ".add-to-cart-btn", function(e) {
        e.preventDefault();
        const button = jQuery(this);
        const movieId = button.data("movie-id");
        const movieTitle = button.data("movie-title");

        button.prop("disabled", true);
        addToCart(movieId, movieTitle);
        setTimeout(() => {
            button.prop("disabled", false);
        }, 50);
    });
}

function addToCart(movieId, movieTitle) {
    jQuery.ajax({
        url: "api/cart",
        method: "POST",
        dataType: "json",
        data: {
            movieId: movieId,
            title: movieTitle,
            action: "add",
        },
        success: function() {
            alert("Successfully added movie!");
        },
        error: function() {
            alert("Failed to add movie.");
        },
    });
}

function removeFromCart(movieId, movieTitle) {
    jQuery.ajax({
        url: "api/cart",
        method: "POST",
        dataType: "json",
        data: {
            movieId: movieId,
            title: movieTitle,
            action: "remove",
        },
        success: function() {
            alert("Successfully decrement movie!");
        },
        error: function() {
            alert("Failed to decrement movie.");
        },
    });
}

function deleteFromCart(movieId, movieTitle) {
    jQuery.ajax({
        url: "api/cart",
        method: "POST",
        dataType: "json",
        data: {
            movieId: movieId,
            title: movieTitle,
            action: "delete",
        },
        success: function() {
            alert("Successfully deleted movie!");
        },
        error: function() {
            alert("Failed to deleted movie.");
        }
    });
}