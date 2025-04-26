/**
 * This example is following frontend and backend separation.
 *
 * Before this .js is loaded, the html skeleton is created.
 *
 * This .js performs three steps:
 *      1. Get parameter from request URL so it know which id to look for
 *      2. Use jQuery to talk to backend API to get the json data.
 *      3. Populate the data to correct html elements.
 */


/**
 * Retrieve parameter from request URL, matching by parameter name
 * @param target String
 * @returns {*}
 */
function getParameterByName(target) {
    // Get request URL (e.g. http://example.com/movie?id=123)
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

/**
 * Handles the data returned by the API, read the jsonObject and populate data into html elements
 * @param resultData jsonObject
 */

function handleResult(resultData) {
    let movieTableBodyElement = jQuery("#movie_table_body");

    let goBackElement = jQuery("#go_back");
    goBackElement.attr("href", sessionStorage.getItem("previousPage"));

    for (let i = 0; i < Math.min(20, resultData.length); i++) {
        let rowHTML = "";
        let movieId = resultData[i]["movieId"];

        const moviePath = "single-movie.html?id=";

        rowHTML += "<tr>";
        rowHTML += "<th>" + `<a href="${moviePath + movieId}">${resultData[i]["movieTitle"]}</a>` + "</th>";
        rowHTML += "<th>" + resultData[i]["movieYear"] + "</th>";
        rowHTML += "<th>" + resultData[i]["movieDirector"] + "</th>";

        // appending genres
        let movieGenres = resultData[i]["movieGenres"];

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


        // appending stars
        let movieStars = resultData[i]["movieStars"];

        let starString = "";
        for (let i = 0; i < movieStars.length; i++) {
            const starName = movieStars[i]["starName"];
            const starId = movieStars[i]["starId"];
            starString += `<a href="single-star.html?id=${starId}">${starName}</a>, `;
        }

        // remove the trailing ", "
        if (movieStars.length > 0) {
            starString = starString.substring(0, starString.length - 2);
        }

        rowHTML += "<th>" + starString + "</th>";
        rowHTML += "<th>" + resultData[i]["movieRating"] + "</th>";
        rowHTML += "</tr>";

        movieTableBodyElement.append(rowHTML);
    }
    //
    // console.log("handleResult: populating star info from resultData");
    //
    // // Get the current url and replace the end path with single-stars
    // const currentURL = window.location.href;
    // const baseURL = currentURL.split("single-movie.html?id=")[0]
    // const starPath = "single-star.html?id=";
    //
    // // populate the star info h3
    // // find the empty h3 body by id "movie_info"
    // let movieInfoElement = jQuery("#movie_info");
    //
    // // append two html <p> created to the h3 body, which will refresh the page
    // movieInfoElement.append("<p>Movie Name: " + resultData[0]["movieTitle"] + "</p>");
    //
    // console.log("handleResult: populating movie table from resultData");
    //
    // // Populate the star table
    // // Find the empty table body by id "movie_table_body"
    // let movieTableBodyElement = jQuery("#movie_table_body");
    //
    // // Concatenate the html tags with resultData jsonObject to create table rows
    // for (let i = 0; i < Math.min(10, resultData.length); i++) {
    //     // Split the names and ids of stars separated by a comma
    //     const starNames = resultData[i]["starNames"].split(",");
    //     const starIds = resultData[i]["starIds"].split(",");
    //     const starMap = Object.fromEntries(
    //         starIds.map((id, index) => [id.trim(), starNames[index].trim()])
    //     );
    //
    //     // Iterate through the starMap create an anchor tag for each star and concatenate them
    //     const starsHTML = Object.entries(starMap)
    //         .map(([id, name]) => `<a href="${baseURL + starPath + id}">${name}</a>`)
    //         .join(", ");
    //
    //
    //     const genreNames = resultData[i]["genres"].split(",");
    //     const genreHTML = genreNames
    //         .map(genre => `<a href="browse.html?genre=${genre.trim()}&movieCount=10&sort=RatingDescTitleAsc&page=1">${genre}</a>`)
    //         .join(", ");
    //
    //     let rowHTML = "";
    //     rowHTML += "<tr>";
    //     rowHTML += "<th>" + resultData[i]["movieTitle"] + "</th>";
    //     rowHTML += "<th>" + resultData[i]["movieYear"] + "</th>";
    //     rowHTML += "<th>" + resultData[i]["movieDirector"] + "</th>";
    //     rowHTML += "<th>" + resultData[i]["movieRating"] + "</th>";
    //     rowHTML += "<th>" + starsHTML + "</th>";
    //     rowHTML += "<th>" + genreHTML + "</th>";
    //     rowHTML += "</tr>";
    //
    //     // Append the row created to the table body, which will refresh the page
    //     movieTableBodyElement.append(rowHTML);
    // }
}

/**
 * Once this .js is loaded, following scripts will be executed by the browser\
 */

// Get id from URL
let movieId = getParameterByName('id');

// Makes the HTTP GET request and registers on success callback function handleResult
jQuery.ajax({
    dataType: "json",  // Setting return data type
    method: "GET",// Setting request method
    url: "api/single-movie?id=" + movieId, // Setting request url, which is mapped by StarsServlet in Stars.java
    success: (resultData) => handleResult(resultData) // Setting callback function to handle data returned successfully by the SingleStarServlet
});