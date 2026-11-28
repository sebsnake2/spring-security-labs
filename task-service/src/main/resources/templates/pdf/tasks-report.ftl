<!DOCTYPE html>
<html xmlns="http://www.w3.org/1999/xhtml">
<head>
    <meta charset="UTF-8" />
    <title>Tasks Report</title>

    <#include "styles.ftl">
</head>

<body>

<h1>Звіт по завданнях</h1>

<div class="muted">
    Сформовано:
    ${report.generatedAt?html}
    (${report.zone?html})
</div>

<div class="muted">
    Кількість записів:
    ${report.totalRecords}
</div>

<table class="report-table">
    <thead>
    <tr>
        <th>ID</th>
        <th>Назва</th>
        <th>Статус</th>
        <th>Пріоритет</th>
        <th>Створено</th>
    </tr>
    </thead>

    <tbody>
    <#list report.tasks as task>
        <tr>
            <td>${task.id}</td>
            <td>${task.title?html}</td>
            <td>${task.status?html}</td>
            <td>${task.priority?html}</td>
            <td>${task.createdAt?html}</td>
        </tr>
    </#list>
    </tbody>
</table>

</body>
</html>