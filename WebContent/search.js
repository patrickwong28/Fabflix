let searchForm = jQuery("#search-form");

function handleSearchResult(resultData, moviesPerPage) {
    const movieTableBodyElement = jQuery("#movie_table_body");
    movieTableBodyElement.empty();
    jQuery("#table_container").show();

    populateTable(resultData, movieTableBodyElement, moviesPerPage);
    setupPagination(resultData, moviesPerPage);
    createAddToCartEventListeners(movieTableBodyElement);
}

function setupPagination(resultData, moviesPerPage) {
    const totalMovies = resultData["totalMovies"] || 0;
    const totalPages = Math.ceil(totalMovies / moviesPerPage);
    const currentPage = parseInt(getParameterByName("page")) || 1;

    jQuery("#page_number").text(`Page ${currentPage} of ${totalPages}`);
    jQuery("#previous_page").prop("disabled", currentPage <= 1);
    jQuery("#next_page").prop("disabled", currentPage >= totalPages);

    setupPaginationButtons(currentPage, totalPages);
}

function setupPaginationButtons(currentPage, totalPages) {
    const title = getParameterByName("title");
    const year = getParameterByName("year");
    const director = getParameterByName("director");
    const star = getParameterByName("star");
    const sortValue = jQuery("#sort_dropdown").val();
    const moviesPerPage = jQuery("#page_dropdown").val();

    const baseUrl = "search.html?";
    let searchParams =
        "title=" + title +
        "&year=" + year +
        "&director=" + director +
        "&star=" + star;

    jQuery("#next_page").off("click").on("click", function () {
        const nextPage = currentPage + 1;
        window.location.href = baseUrl + searchParams +
            "&movieCount=" + moviesPerPage +
            "&sort=" + sortValue +
            "&page=" + nextPage;
    });

    jQuery("#previous_page").off("click").on("click", function () {
        const prevPage = currentPage - 1;
        window.location.href = baseUrl + searchParams +
            "&movieCount=" + moviesPerPage +
            "&sort=" + sortValue +
            "&page=" + prevPage;
    });
}

function createSearchUrl() {
    const title = getParameterByName("title");
    const year = getParameterByName("year");
    const director = getParameterByName("director");
    const star = getParameterByName("star");

    const sortParam = jQuery("#sort_dropdown").val();
    const pageParam = getParameterByName("page");
    const moviesPerPageParam = jQuery("#page_dropdown").val();

    let searchUrl = "api/search?title=" + title +
        "&year=" + year +
        "&director=" + director +
        "&star=" + star +
        "&movieCount=" + moviesPerPageParam +
        "&sort=" + sortParam +
        "&page=" + pageParam;

    return searchUrl;
}

function submitSearchForm(formSubmitEvent) {
    formSubmitEvent.preventDefault();
    const title = jQuery("#title").val();
    const year = jQuery("#year").val();
    const director = jQuery("#director").val();
    const star = jQuery("#star").val();
    const sortValue = jQuery("#sort_dropdown").val() || "RatingDescTitleAsc";
    const moviesPerPage = jQuery("#page_dropdown").val() || "10";

    queryString =
        "title=" + title +
        "&year=" + year +
        "&director=" + director +
        "&star=" + star +
        "&movieCount=" + moviesPerPage +
        "&sort=" + sortValue +
        "&page=1";

    const redirectUrl = "search.html?" + queryString;

    window.location.href = redirectUrl;
}

jQuery("#page_dropdown, #sort_dropdown").on("change", function() {
    const title = getParameterByName("title");
    const year = getParameterByName("year");
    const director = getParameterByName("director");
    const star = getParameterByName("star");
    const sortValue = jQuery("#sort_dropdown").val();
    const moviesPerPage = jQuery("#page_dropdown").val();

    window.location.href = "search.html?" +
        "title=" + title +
        "&year=" + year +
        "&director=" + director +
        "&star=" + star +
        "&movieCount=" + moviesPerPage +
        "&sort=" + sortValue +
        "&page=1";
});

$(document).ready(function() {
    const title = getParameterByName("title");
    const year = getParameterByName("year");
    const director = getParameterByName("director");
    const star = getParameterByName("star");
    jQuery("#title").val(title);
    jQuery("#year").val(year);
    jQuery("#director").val(director);
    jQuery("#star").val(star);

    jQuery("#page_dropdown").val(getParameterByName("movieCount"));
    jQuery("#sort_dropdown").val(getParameterByName("sort"));

    const moviesPerPage = jQuery("#page_dropdown").val();

    jQuery.ajax({
        url: createSearchUrl(),
        method: "GET",
        dataType: "json",
        success: (resultData) => handleSearchResult(resultData, moviesPerPage),
    });



    searchForm.submit(submitSearchForm);
});
