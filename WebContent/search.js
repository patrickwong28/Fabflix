let searchForm = jQuery("#search-form");

function handleSearchResult(resultData) {
    let movieTableBodyElement = jQuery("#movie_table_body");
    movieTableBodyElement.empty();
    populateTable(resultData, movieTableBodyElement, 20);
}


function submitSearchForm(formSubmitEvent) {
    formSubmitEvent.preventDefault();
    let queryString = searchForm.serialize();

    $.ajax({
        url: "api/search?" + queryString,
        method: "GET",
        success: (resultData) => handleSearchResult(resultData)
    });
}

searchForm.submit(submitSearchForm);