<!DOCTYPE html>
<html lang="ru">
<head>
    <meta charset="UTF-8">
    <meta name="viewport"
          content="width=device-width, initial-scale=1.0, maximum-scale=1.0">
    <title>Выдать книгу</title>
    <link rel="stylesheet" href="css/forms.css">
</head>
<body>

<main>
    <div class="container">
        <h1>Выдать книгу сотруднику</h1>

        <form method="post" action="/givebook">
            <div class="form-element">
                <label for="employeeId">ID сотрудника:</label>
                <input type="number" id="employeeId" name="employeeId" required>
            </div>

            <div class="form-element">
                <label for="bookId">ID книги:</label>
                <input type="number" id="bookId" name="bookId" required>
            </div>

            <#if message??>
                <div class="form-element">
                    <p><strong>${message}</strong></p>
                </div>
            </#if>

            <button type="submit">Выдать книгу</button>
        </form>
    </div>
</main>

</body>
</html>
