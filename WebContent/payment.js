function paymentError() {
    jQuery("#payment_failed").show();
}

function paymentSuccess(response) {
    let confirmationTableBodyElement = jQuery("#confirmation_table_body");
    confirmationTableBodyElement.empty();

    let totalPrice = 0;

    for (let i = 0; i < response.length; i++) {
        let rowHTML = "";
        rowHTML += "<tr>";
        rowHTML += "<th>" + response[i]["saleId"] + "</th>";
        rowHTML += "<th>" + response[i]["movieTitle"] + "</th>";
        rowHTML += "<th>" + response[i]["movieQuantity"] + "</th>";
        rowHTML += "</tr>";
        confirmationTableBodyElement.append(rowHTML);

        totalPrice += 9.99 * parseInt(response[i]["movieQuantity"]);
    }

    jQuery("#total_price").text("Total: $" + totalPrice.toFixed(2));

    jQuery("#payment_page").hide();
    jQuery("#confirmation_page").show();
}

jQuery(document).ready(function() {
    jQuery("#payment_page").show();

    jQuery.ajax({
        url: "api/cart",
        type: "GET",
        dataType: "json",
        success: function(response) {
            let totalPrice = 0;
            for (let i = 0; i < response.length; i++) {
                totalPrice += 9.99 * parseInt(response[i]["count"]);  // assuming each item costs $9.99
            }
            jQuery("#payment_total_price").text("Total Price: $" + totalPrice.toFixed(2));
        },
    });

    let paymentForm = jQuery("#payment_form");
    paymentForm.submit(function(event) {
        event.preventDefault();

        let formData = paymentForm.serialize();

        jQuery.ajax({
            url: "api/order",
            type: "POST",
            data: formData,
            dataType: "json",
            success: paymentSuccess,
            error: paymentError,
        });
    });
});