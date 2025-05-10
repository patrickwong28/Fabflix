function handleSuccess(resultData) {
    $("#add-success").text("Star [" + resultData["starName"] + "] added successfully!");
    $("#add-failure").text("");
    $("#add-star-form")[0].reset();
}

function handleError() {
    $("#add-failure").text("Failed to add star.");
    $("#add-success").text("");
}

$(document).ready(function () {
    $("#add-star-form").on("submit", function (event) {
        event.preventDefault();

        const starName = $("#star-name").val().trim();
        const birthYear = $("#birth-year").val().trim();

        if (!starName) {
            $("#add-failure").text("Star name is required.");
            return;
        }

        $.ajax({
            type: "POST",
            url: "../api/single-star",
            contentType: "application/json",
            data: JSON.stringify({
                starName: starName,
                birthYear: birthYear ? parseInt(birthYear) : 0,
            }),
            success: handleSuccess,
            error: handleError,
        });
    });
});
