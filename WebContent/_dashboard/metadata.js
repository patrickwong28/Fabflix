function populatePageWithTables(resultData) {
    const container = $("#metadata-container");

    const tables = resultData["tables"];
    for (let i = 0; i < tables.length; i++) {
        const tableName = tables[i]["tableName"];
        const columns = tables[i]["columns"];

        const tableHTML = $(`
            <div class="container my-4">
                <div class="card mb-4">
                    <div class="text-center m-4">
                        <h5 class="mb-0">${tableName}</h5>
                    </div>
                    <div class="card-body">
                        <table class="table table-striped">
                            <thead>
                                <tr>
                                    <th>Column Name</th>
                                    <th>Data Type</th>
                                </tr>
                            </thead>
                            <tbody></tbody>
                        </table>
                    </div>
                </div>
            </div>
        `);

        const tbody = tableHTML.find("tbody");
        for (let j = 0; j < columns.length; j++) {
            const rowHTML = $(`
                        <tr>
                            <td>${columns[j]["columnName"]}</td>
                            <td>${columns[j]["columnType"]}</td>
                        </tr>
                    `);
            tbody.append(rowHTML);
        }
        container.append(tableHTML);
    }
}


$(document).ready(function () {
    $.ajax({
        url: "../api/database-metadata",
        method: "GET",
        dataType: "json",
        success: populatePageWithTables,
    });
});