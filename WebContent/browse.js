function handleSearchResult(resultData) {
    let movieTableBodyElement = jQuery("#movie_table_body");
    movieTableBodyElement.empty();
    populateTable(resultData, movieTableBodyElement, 20);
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