<!DOCTYPE html>
<html lang="en">

<head>
    <meta charset="UTF-8">
    <title>Thank you!!</title>
    <link rel="stylesheet" href="css/candidates.css">
</head>

<body>
    <#if candidateNotFound>
        <div class="container flex flex-col align-center">
            <h1>The candidate has not been found!</h1>
            <main class="flex flex-wrap align-center">
                <div class="card">
                    <div class="flex flex-col align-center" href="#">
                        <img src= "images/anon.jpeg">
                        <p>Incorrect data has been entered</p>
                    </div>
                </div>
                <a class="back flex align-center" href="/">back to main</a>
            </main>
        </div>
    <#elseif isVoted>
    <div class="container flex flex-col align-center">
        <h1>You have already voted!</h1>
        <main class="flex flex-wrap align-center">
            <div class="card">
                <div class="flex flex-col align-center" href="#">
                    <img src= "images/${voted.photo}">
                    <p>Your choice is ${voted.name}</p>
                    <p>He has ${voted.percent}% of the votes</p>
                </div>
            </div>
            <a class="back flex align-center" href="/">back to main</a>
        </main>
    </div>
    <#else>
    <div class="container flex flex-col align-center">
        <h1>Thank you for your vote!</h1>
        <main class="flex flex-wrap align-center">
            <div class="card">
                <div class="flex flex-col align-center" href="#">
                    <img src= "images/${voted.photo}">
                    <p>Thank you for your vote!</p>
                </div>
            </div>
            <a class="back flex align-center" href="/">back to main</a>
        </main>
    </div>
    </#if>
</body>

</html>