<!doctype html>
<html lang="en">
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
        <h1>Информация о книге</h1>
        <ul>
            <#list books as book>
                <li>ID книги: ${book.id}</li>
                <li>Название книги: ${book.title}</li>
                <li>Автор книги: ${book.author}</li>
                <li>
                    <#if book.issued>
                        Выдана (сотруднику под номером ID: ${book.issuedToEmployeeId})
                    <#else>
                        Свободна
                    </#if>
                </li>
                <l><a href="/books">Назад к списку</a></l>
                <p></p>
            </#list>
        </ul>
    </div>
</body>
</html>