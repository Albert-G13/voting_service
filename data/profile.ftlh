<!DOCTYPE html>
<html lang="ru">
<head>
    <meta charset="UTF-8">
    <meta content="width=device-width, user-scalable=no, initial-scale=1.0, maximum-scale=1.0, minimum-scale=1.0"
          name="viewport">
    <meta content="ie=edge" http-equiv="X-UA-Compatible">
    <title>User Profile</title>
    <link href="css/forms.css" rel="stylesheet">
</head>
<body>

<main>
    <div class="container">
        <h1>User profile</h1>

        <div class="form-element">
            <p><strong>ID:</strong> ${id}</p>
            <p><strong>Email:</strong> ${email}</p>
            <p><strong>Имя:</strong> ${firstName}</p>
        </div>

        <#if currentBooks??>
            <h3>Текущие книги:</h3>
            <#if currentBooks?size == 0>
                <p>Нет выданных книг</p>
            <#else>
                <ul>
                    <#list currentBooks as book>
                        <li>${book.title}</li>
                    </#list>
                </ul>
            </#if>

            <h3>Книги, которые вы брали ранее:</h3>
            <#if prevBooks?size == 0>
                <p>Пока нет</p>
            <#else>
                <ul>
                    <#list prevBooks as book>
                        <li>${book.title}</li>
                    </#list>
                </ul>
            </#if>
        </#if>

        <#if showLogout?? && showLogout>
            <p><a href="/logout">Выйти из аккаунта</a></p>
        </#if>
    </div>
</main>

</body>
</html>