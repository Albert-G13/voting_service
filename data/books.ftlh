<!doctype html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport"
          content="width=device-width, user-scalable=no, initial-scale=1.0, maximum-scale=1.0, minimum-scale=1.0">
    <meta http-equiv="X-UA-Compatible" content="ie=edge">
    <title>Список книг</title>
    <link href="css/freemarker.css" rel="stylesheet">
</head>

<body>
    <div class="container">
        <h1>Список книг</h1>
        <ul>
            <#list books as book>
                <img src="${book.imageUrl}" alt="${book.title}" width="150">
                <li>ID книги: ${book.id}</li>
                <li>Название книги: ${book.title}</li>
                <l><a href="/book?id=${book.id}">Подробнее</a> о книге</l>
                <p></p>
            </#list>
        </ul>
    </div>
</body>
</html>