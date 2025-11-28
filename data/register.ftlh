<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <title>Registration</title>
    <link rel="stylesheet" href="/css/forms.css">
</head>
<body>

<main>
    <form action="/register" method="post">
        <fieldset>
            <div class="legend">
                <p>Create account</p>
                <img src="/images/1.jpg" style="display:block; width: 200px; height: 200px;">
            </div>

            <div class="form-element">
                <label for="email">email</label>
                <input type="email" name="email" id="email" placeholder="your email" required autofocus>
            </div>

            <div class="form-element">
                <label for="firstName">name</label>
                <input type="text" name="firstName" id="firstName" placeholder="you name" required>
            </div>

            <div class="form-element">
                <label for="password">password</label>
                <input type="password" name="password" id="password" placeholder="you password"  required>
            </div>

            <div class="hr-line">
                <span class="details">one more step to go</span>
            </div>

            <div class="form-element">
                <button class="register-button" type="submit">Register!</button>
            </div>
        </fieldset>
    </form>
</main>

</body>
</html>
