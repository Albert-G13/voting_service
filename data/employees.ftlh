<!doctype html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport"
          content="width=device-width, user-scalable=no, initial-scale=1.0, maximum-scale=1.0, minimum-scale=1.0">
    <meta http-equiv="X-UA-Compatible" content="ie=edge">
    <title>Сотрудники и их книги</title>
    <link href="css/freemarker.css" rel="stylesheet">
</head>
<body>
    <div class="container">
        <h1>Список сотрудников</h1>
        <ul>
            <#list employees as employeeModel>
                <li>
                    ${employeeModel.employee.firstName} ${employeeModel.employee.lastName}
                    <ul>
                        <li>Книги взял сейчас:
                            <#list employeeModel.currentBooks as book>
                                ${book.title}<#if book?has_next>, </#if>
                            </#list>
                        </li>
                        <li>Прошлые книги:
                            <#list employeeModel.previousBooks as book>
                                ${book.title}<#if book?has_next>, </#if>
                            </#list>
                        </li>
                        <p></p>
                    </ul>
                </li>
            </#list>
        </ul>
        <p><a href="/book">Перейти</a> к книге</p>
    </div>
</body>
</html>