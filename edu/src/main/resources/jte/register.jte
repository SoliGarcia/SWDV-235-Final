@template.jte.layout(
    title = "Register",
    content = @`
      <main class="row justify-content-center">
        <div class="col-md-6 col-lg-5">
          <h1>Online Orders</h1>
          <h2>Create account</h2>
          <form id="register">
            <div class="mb-3">
              <label class="form-label" for="username">Username</label>
              <input class="form-control" id="username" name="username" required maxlength="50">
            </div>
            <div class="mb-3">
              <label class="form-label" for="email">Email</label>
              <input class="form-control" id="email" name="email" type="email" required maxlength="255">
            </div>
            <div class="mb-3">
              <label class="form-label" for="firstName">First name</label>
              <input class="form-control" id="firstName" name="firstName" required maxlength="100">
            </div>
            <div class="mb-3">
              <label class="form-label" for="lastName">Last name</label>
              <input class="form-control" id="lastName" name="lastName" required maxlength="100">
            </div>
            <div class="mb-3">
              <label class="form-label" for="password">Password</label>
              <input class="form-control" id="password" name="password" type="password" required minlength="8">
            </div>
            <button class="btn btn-primary" type="submit">Register</button>
          </form>
          <p id="error" class="text-danger mt-3" role="alert"></p>
          <p><a href="/login">Back to login</a></p>
        </div>
      </main>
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
    `
)
