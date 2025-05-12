/* global grecaptcha */

console.log("Dashboard Login.js loaded");

function handleResult(res) {
    const pathParts = window.location.pathname.split("/");
    window.location.href = `/${pathParts[1]}/_dashboard/`;
}

function handleError(res) {
    let errorInfoElement = jQuery("#error_info");

    try {
        const json = JSON.parse(res.responseText);
        const errorMessage = json["errorMessage"];
        errorInfoElement.text(errorMessage);
    } catch (error) {
        console.log("Couldn't parse the error response:", error);
    }
}

jQuery(document).ready(function () {
    jQuery("#login_form").submit(function (e) {
        e.preventDefault();

        const email = jQuery("#email_input").val();
        const password = jQuery("#password_input").val();
        const recaptchaResponse = grecaptcha.getResponse();

        jQuery.ajax({
            dataType: "json",
            method: "POST",
            url: "../api/login",
            data: {
                email: email,
                password: password,
                "g-recaptcha-response": recaptchaResponse,
                type: "employee",
            },
            success: (res) => handleResult(res),
            error: (res) => handleError(res)
        });
    });
});