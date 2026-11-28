<style>
    @page {
        size: A4;
        margin: 20mm 15mm 22mm 15mm;

        @bottom-center {
            content: "Page " counter(page) " of " counter(pages);
            font-family: 'Lab12Font';
            font-size: 9px;
            color: #666666;
        }
    }

    body {
        font-family: 'Lab12Font';
        font-size: 11px;
        color: #222222;
    }

    h1 {
        font-size: 22px;
        margin-bottom: 6px;
    }

    .muted {
        color: #666666;
        font-size: 10px;
    }

    table {
        width: 100%;
        border-collapse: collapse;
        margin-top: 20px;
    }

    .report-table {
        -fs-table-paginate: paginate;
    }

    .report-table thead {
        display: table-header-group;
    }

    .report-table tr {
        page-break-inside: avoid;
    }

    th,
    td {
        border: 1px solid #cccccc;
        padding: 7px;
        text-align: left;
        vertical-align: top;
    }

    th {
        background: #eeeeee;
    }

    .details-table th {
        width: 30%;
    }

    .description {
        white-space: pre-wrap;
    }

    .summary {
        margin-top: 20px;
        padding: 10px;
        border: 1px solid #cccccc;
    }
</style>