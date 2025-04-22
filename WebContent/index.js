
/**
 * Handles the data returned by the API, read the jsonObject and populate data into html elements
 * @param resultData jsonObject
 */

function handleResult(resultData) {
    let movieTableBodyElement = jQuery("#movie_table_body");
    populateTable(resultData, movieTableBodyElement, 20);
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
