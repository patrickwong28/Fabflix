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

        const moviePath = "single-movie.html?id=";

        rowHTML += "<tr>";
        rowHTML += "<th>" + `<a href="${moviePath + movieId}" onclick="saveCurrentPage()">${movies[i]["movieTitle"]}</a>` + "</th>";
        rowHTML += "<th>" + movies[i]["movieYear"] + "</th>";
        rowHTML += "<th>" + movies[i]["movieDirector"] + "</th>";

        // appending genre (cap 3)
        let movieGenres = movies[i]["movieGenres"];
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
        rowHTML += "</tr>";

        tableElement.append(rowHTML);
    }
}