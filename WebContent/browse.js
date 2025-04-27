function handleSearchResult(resultData, moviesPerPage) {
    const movieTableBody = jQuery("#movie_table_body");
    movieTableBody.empty();

    let currentBrowse = jQuery("#current_browse");
    let currentGenre = getParameterByName("genre");
    let currentLetter = getParameterByName("letter");
    if (currentGenre) {
        currentBrowse.text("Current Genre: " + currentGenre);
    }
    else {
        currentBrowse.text("Current letter: " + currentLetter);
    }

    populateTable(resultData, movieTableBody, moviesPerPage);
    setupPagination(resultData, moviesPerPage);
    createAddToCartEventListeners(movieTableBody);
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
    const letterParam = getParameterByName("letter");
    const genreParam = getParameterByName("genre");
    const sortValue = jQuery("#sort_dropdown").val();
    const moviesPerPage = jQuery("#page_dropdown").val();
    const baseUrl = "browse.html?";

    jQuery("#next_page").on("click", function() {
        const nextPage = currentPage + 1;
        const paramType = letterParam ? "letter=" + letterParam : "genre=" + genreParam;
        window.location.href = baseUrl + paramType +
            "&movieCount=" + moviesPerPage +
            "&sort=" + sortValue +
            "&page=" + nextPage;
    });

    jQuery("#previous_page").on("click", function() {
        const prevPage = currentPage - 1;
        const paramType = letterParam ? "letter=" + letterParam : "genre=" + genreParam;
        window.location.href = baseUrl + paramType +
            "&movieCount=" + moviesPerPage +
            "&sort=" + sortValue +
            "&page=" + prevPage;
    });
}

function handleHyperlinks(resultData) {
    const moviesPerPage = jQuery("#page_dropdown").val();
    const sortValue = jQuery("#sort_dropdown").val();

    generateGenreLinks(resultData, moviesPerPage, sortValue);
    generateAlphanumericLinks(moviesPerPage, sortValue);
}

function generateGenreLinks(genres, moviesPerPage, sortValue) {
    const genreListElement = jQuery("#genre_list");
    genreListElement.append("<span>| </span>");

    genres.forEach(genre => {
        genreListElement.append(
            "<a href='browse.html?genre=" + genre +
            "&movieCount=" + moviesPerPage +
            "&sort=" + sortValue +
            "&page=1" +
            "'>" + genre + "</a>"
        );
        genreListElement.append("<span> | </span>");
    });
}

function generateAlphanumericLinks(moviesPerPage, sortValue) {
    const alphanumericChars = [
        "A","B","C","D","E","F","G","H","I","J","K","L","M","N",
        "O","P","Q","R","S","T","U","V","W","X","Y","Z",
        "0","1","2","3","4","5","6","7","8","9","*"
    ];

    const alphanumericListElement = jQuery("#alphanumeric_list");
    alphanumericListElement.append("<span>| </span>");

    alphanumericChars.forEach(char => {
        alphanumericListElement.append(
            "<a href='browse.html?letter=" + char +
            "&movieCount=" + moviesPerPage +
            "&sort=" + sortValue +
            "&page=1" +
            "'>" + char + "</a>"
        );
        alphanumericListElement.append("<span> | </span>");
    });
}

function createSearchUrl() {
    const letterParam = getParameterByName("letter");
    const genreParam = getParameterByName("genre");
    const sortParam = jQuery("#sort_dropdown").val();
    const pageParam = getParameterByName("page");
    const moviesPerPageParam = jQuery("#page_dropdown").val();

    let searchUrl = "api/search?";

    if (letterParam) {
        searchUrl +=
            "letter=" + letterParam +
            "&movieCount=" + moviesPerPageParam +
            "&sort=" + sortParam +
            "&page=" + pageParam;
    } else if (genreParam) {
        searchUrl +=
            "genre=" + genreParam +
            "&movieCount=" + moviesPerPageParam +
            "&sort=" + sortParam +
            "&page=" + pageParam;
    }

    return searchUrl;
}

function loadMovies() {
    const moviesPerPageParam = jQuery("#page_dropdown").val();

    jQuery.ajax({
        url: createSearchUrl(),
        method: "GET",
        dataType: "json",
        success: (resultData) => handleSearchResult(resultData, moviesPerPageParam)
    });
}

const letterParam = getParameterByName("letter");
const genreParam = getParameterByName("genre");
const moviesPerPageParam = getParameterByName("movieCount");
const sortParam = getParameterByName("sort");

if (moviesPerPageParam) {
    jQuery("#page_dropdown").val(moviesPerPageParam);
}

if (sortParam) {
    jQuery("#sort_dropdown").val(sortParam);
}

jQuery.ajax({
    dataType: "json",
    method: "GET",
    url: "api/genres",
    success: handleHyperlinks,
});

if (letterParam || genreParam) {
    jQuery("#browse_container").hide();
    jQuery("#table_container").show();
    loadMovies();
} else {
    jQuery("#browse_container").show();
    jQuery("#table_container").hide();
}

jQuery("#page_dropdown, #sort_dropdown").on("change", function() {
    if (letterParam || genreParam) {
        const letterParam = getParameterByName("letter");
        const genreParam = getParameterByName("genre");
        const sortValue = jQuery("#sort_dropdown").val();
        const moviesPerPage = jQuery("#page_dropdown").val();
        const baseUrl = "browse.html?";

        const paramType = letterParam ? "letter=" + letterParam : "genre=" + genreParam;

        const newUrl = baseUrl + paramType +
            "&movieCount=" + moviesPerPage +
            "&sort=" + sortValue +
            "&page=1";

        window.location.href = newUrl;
    }
});