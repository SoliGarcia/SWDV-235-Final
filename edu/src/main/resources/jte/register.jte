<!doctype html>
<html lang="en">
<head>
    <meta charset="utf-8">
    <title>Register</title>
</head>
<body>
    <h1>Online Orders</h1>
    <h2>Create account</h2>
    <form id="register">
        <p><label>Username <input name="username" required maxlength="50"></label></p>
        <p><label>Email <input name="email" type="email" required maxlength="255"></label></p>
        <p><label>First name <input name="firstName" required maxlength="100"></label></p>
        <p><label>Last name <input name="lastName" required maxlength="100"></label></p>
        <p><label>Password <input name="password" type="password" required minlength="8"></label></p>
        <button>Register</button>
    </form>
    <p id="error"></p>
    <p><a href="/login.html">Back to login</a></p>
    <script>
        document.getElementById("register").onsubmit = async function (event) {
            event.preventDefault();
            const form = new FormData(event.target);
            try {
                const response = await fetch("/register", {
                    method: "POST",
                    headers: { "Content-Type": "application/json" },
                    body: JSON.stringify(Object.fromEntries(form))
                });
                if (response.ok) {
                    location.href = response.headers.get("Location") || "/orders";
                } else {
                    document.getElementById("error").textContent = await response.text();
                }
            } catch (error) {
                document.getElementById("error").textContent = "Registration failed.";
            }
        };
    </script>
</body>
</html>
