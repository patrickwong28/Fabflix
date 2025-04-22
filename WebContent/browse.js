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

function handleSearchResult(resultData) {
    let movieTableBodyElement = jQuery("#movie_table_body");
    movieTableBodyElement.empty();

    for (let i = 0; i < Math.min(20, resultData.length); i++) {
        let rowHTML = "";
        let movieId = resultData[i]["movieId"];

        const moviePath = "single-movie.html?id=";

        rowHTML += "<tr>";
        rowHTML += "<th>" + `<a href="${moviePath + movieId}">${resultData[i]["movieTitle"]}</a>` + "</th>";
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
}

function handleHyperlinks(resultData) {
    let genreListElement = jQuery("#genre_list");
    genreListElement.append("<span> | </span>");
    for (let genre of resultData) {
        genreListElement.append("<a href=browse.html?genre=" + genre + ">" + genre + "</a>");
        genreListElement.append("<span> | </span>");
    }

    const alphanumericArray = [
        "A","B","C","D","E","F","G",
        "H","I","J","K","L","M","N",
        "O","P","Q","R","S","T","U",
        "V","W","X","Y","Z",
        "0","1","2","3","4","5","6","7","8","9",
        "*"
    ];

    let alphanumericListElement = jQuery("#alphanumeric_list");
    alphanumericListElement.append("<span> | </span>");
    for (let char of alphanumericArray) {
        alphanumericListElement.append("<a href=browse.html?letter=" + char + ">" + char + "</a>");
        alphanumericListElement.append("<span> | </span>");
    }
}

const letterParam = getParameterByName("letter");
const genreParam = getParameterByName("genre");

if (letterParam || genreParam) {
    jQuery("#browse_container").hide();
    jQuery("#table_container").show();

    if (letterParam) {
        jQuery.ajax({
            url: "api/search?letter=" + letterParam,
            method: "GET",
            success: (resultData) => handleSearchResult(resultData)
        });
    }
    else {
        jQuery.ajax({
            url: "api/search?genre=" + genreParam,
            method: "GET",
            success: (resultData) => handleSearchResult(resultData)
        });
    }
}


jQuery.ajax({
    dataType: "json",
    method: "GET",
    url: "api/genres",
    success: (resultData) => handleHyperlinks(resultData)
});