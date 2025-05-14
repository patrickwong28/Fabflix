function handleSuccess(resultData) {
    $("#add-success").text(
        "Movie added successfully! " +
        "MovieId: " + resultData["movieId"] + ", " +
        "StarId: " + resultData["starId"] + ", " +
        "GenreId: " + resultData["genreId"]
    );

    $("#add-failure").text("");
    $("#add-movie-form")[0].reset();
}

function handleError() {
    $("#add-failure").text("Failed to add star: Duplicate Movie!");
    $("#add-success").text("");
}

$(document).ready(function () {
    $("#add-movie-form").on("submit", function (event) {
        event.preventDefault();

        const movieTitle = $("#movie-title").val().trim();
        const movieYear = $("#movie-year").val().trim();
        const movieDirector = $("#movie-director").val().trim();
        const starName = $("#star-name").val().trim();
        const birthYear = $("#birth-year").val().trim();
        const genreName = $("#genre-name").val().trim();

        $.ajax({
            type: "POST",
            url: "../api/single-movie",
            contentType: "application/json",
            data: JSON.stringify({
                movieTitle: movieTitle,
                movieYear: parseInt(movieYear),
                movieDirector: movieDirector,
                starName: starName,
                starBirthYear: birthYear ? parseInt(birthYear) : 0,
                genreName: genreName
            }),
            success: handleSuccess,
            error: handleError,
        });
    });
});