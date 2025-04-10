/**
 * Handles the data returned by the API, read the jsonObject and populate data into html elements
 * @param resultData jsonObject
 */

function handleResult(resultData) {
    console.log("handleResult: populating movie table from resultData");

    // Populate the star table
    // Find the empty table body by id "movie_table_body"
    let movieTableBodyElement = jQuery("#movie_table_body");

    // Concatenate the html tags with resultData jsonObject to create table rows
    for (let i = 0; i < Math.min(20, resultData.length); i++) {
        let rowHTML = "";
        rowHTML += "<tr>";
        rowHTML += "<th>" + resultData[i]["movie_title"] + "</th>";
        rowHTML += "<th>" + resultData[i]["movie_year"] + "</th>";
        rowHTML += "<th>" + resultData[i]["movie_director"] + "</th>";

        // cap genres to 3
        let movieGenres = resultData[i]["movie_genres"];
        const genreArray = movieGenres.split(", ");

        let genreString = "";
        for (let i = 0; i < Math.min(3, genreArray.length); i++) {
            genreString += genreArray[i] + ", ";
        }

        // remove the trailing ", "
        if (genreArray.length > 0) {
            genreString = genreString.substring(0, genreString.length - 2);
        }
        rowHTML += "<th>" + genreString + "</th>";

        // cap stars to 3
        let movieStars = resultData[i]["movie_stars"];
        const starArray = movieStars.split(", ");

        let starString = "";
        for (let i = 0; i < Math.min(3, starArray.length); i++) {
            starString += starArray[i] + ", ";
        }

        if (starArray.length > 0) {
            starString = starString.substring(0, starString.length - 2);
        }
        rowHTML += "<th>" + starString + "</th>";

        rowHTML += "<th>" + resultData[i]["movie_rating"] + "</th>";

        rowHTML += "</tr>";

        // Append the row created to the table body, which will refresh the page
        movieTableBodyElement.append(rowHTML);
    }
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
