@template.jte.layout(
    title = "Login",
    content = @`
      <main class="row justify-content-center">
        <div class="col-md-6 col-lg-5">
          <h1>Online Orders</h1>
          <h2>Login</h2>
          <form action="/login" method="post">
            <div class="mb-3">
              <label class="form-label" for="username">Username</label>
              <input class="form-control" id="username" name="username" required maxlength="50">
            </div>
            <div class="mb-3">
              <label class="form-label" for="password">Password</label>
              <input class="form-control" id="password" name="password" type="password" required>
            </div>
            <button class="btn btn-primary" type="submit">Login</button>
          </form>
          <p class="mt-3"><a href="/register">Create an account</a></p>
        </div>
      </main>
    `
)
