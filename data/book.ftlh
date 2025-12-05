<!doctype html>
<html lang="en" xmlns="http://www.w3.org/1999/html">
<head>
    <meta charset="UTF-8">
    <meta name="viewport"
          content="width=device-width, user-scalable=no, initial-scale=1.0, maximum-scale=1.0, minimum-scale=1.0">
    <meta http-equiv="X-UA-Compatible" content="ie=edge">
    <title>Информация о книге</title>
    <link href="css/freemarker.css" rel="stylesheet">
</head>
    <body>
        <div class="container">
            <#if message??>
                <h2>${message}</h2>
                <p><a href="/books">Назад</a></p>
            </#if>

            <h1>${book.title}</h1>

            <img src="${book.imageUrl}" alt="${book.title}" width="200">

            <p><strong>ID:</strong> ${book.id}</p>
            <p><strong>Автор:</strong> ${book.author}</p>
            <p><strong>Название:</strong> ${book.title}</p>

            <p>
                <#if book.issued>
                    Статус: Выдана (сотруднику с ID: ${book.issuedToEmployeeId})
                <#else>
                    Статус: Свободна
                </#if>
            </p>

            <p><a href="/books">Назад к списку</a></p>
        </div>
    </body>
</html>