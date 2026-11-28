<!DOCTYPE html>
<html xmlns="http://www.w3.org/1999/xhtml">
<head>
    <meta charset="UTF-8" />
    <title>Task Confirmation</title>

    <#include "styles.ftl">
</head>

<body>

<h1>Підтвердження завдання</h1>

<div class="muted">
    Документ сформовано:
    ${task.generatedAt?html}
    (${task.zone?html})
</div>

<table class="details-table">
    <tr>
        <th>ID</th>
        <td>${task.taskId}</td>
    </tr>

    <tr>
        <th>Назва</th>
        <td>${task.title?html}</td>
    </tr>

    <tr>
        <th>Опис</th>
        <td class="description">
            ${task.description?html}
        </td>
    </tr>

    <tr>
        <th>Статус</th>
        <td>${task.status?html}</td>
    </tr>

    <tr>
        <th>Пріоритет</th>
        <td>${task.priority?html}</td>
    </tr>

    <tr>
        <th>Створено</th>
        <td>${task.createdAt?html}</td>
    </tr>
</table>

<div class="summary">
    <strong>Підсумок</strong><br />
    Кількість записів: ${task.totalItems}<br />
    Знижка: ${task.discountPercent}%
</div>

</body>
</html>