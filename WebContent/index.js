
/**
 * Handles the data returned by the API, read the jsonObject and populate data into html elements
 * @param resultData jsonObject
 */

function handleResult(resultData) {
    let movieTableBodyElement = jQuery("#movie_table_body");

    for (let i = 0; i < Math.min(20, resultData.length); i++) {
        let rowHTML = "";
        let movieId = resultData[i]["movieId"];

        const moviePath = "single-movie.html?id=";

        rowHTML += "<tr>";
        rowHTML += "<th>" + `<a href="${moviePath + movieId}" onclick="saveCurrentPage()">${resultData[i]["movieTitle"]}</a>` + "</th>";
        rowHTML += "<th>" + resultData[i]["movieYear"] + "</th>";
        rowHTML += "<th>" + resultData[i]["movieDirector"] + "</th>";

        // appending genre (cap 3)
        let movieGenres = resultData[i]["movieGenres"];
        let genreString = "";
        for (let i = 0; i < Math.min(3, movieGenres.length); i++) {
            genreString += movieGenres[i] + ", ";
        }

        // remove the trailing ", "
        if (movieGenres.length > 0) {
            genreString = genreString.substring(0, genreString.length - 2);
        }
        rowHTML += "<th>" + genreString + "</th>";


        // appending stars (cap 3)
        let movieStars = resultData[i]["movieStars"];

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

        let movieTitle = resultData[i]["movieTitle"];
        rowHTML += "<th>" + starString + "</th>";
        rowHTML += "<th>" + resultData[i]["movieRating"] + "</th>";
        rowHTML += `<th><button class="btn btn-success add-to-cart-btn" data-movie-id="${movieId}" data-movie-title="${movieTitle}">Add to Cart</button></th>`;
        rowHTML += "</tr>";

        movieTableBodyElement.append(rowHTML);
    }

    createAddToCartEventListeners(movieTableBodyElement);
}

/**
 * Once this .js is loaded, following scripts will be executed by the browser\
 */

jQuery.ajax({
    dataType: "json",
    method: "GET",
    url: "api/movie-list",
    success: (resultData) => handleResult(resultData)
});
