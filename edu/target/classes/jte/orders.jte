@import java.util.List
@import cwi.edu.Order
@import cwi.edu.User

@param User user
@param List<Order> orders
@param boolean isAdmin

@template.jte.layout(
    title = "Orders",
    showLogout = true,
    content = @`
      <main>
        <h1>Welcome, ${user.getUsername()}</h1>

        <h2>Create an order</h2>
        <form action="/orders" method="post" class="mb-4">
            <button class="btn btn-primary" type="submit">Create order</button>
        </form>

        <h2>${isAdmin ? "All orders" : "Your orders"}</h2>
        @if(orders.isEmpty())
            <p>${isAdmin ? "There are no orders yet." : "You do not have any orders yet."}</p>
        @else
            <div class="table-responsive">
                <table class="table table-striped">
                    <thead>
                        <tr>
                            @if(isAdmin)
                                <th scope="col">Customer ID</th>
                            @endif
                            <th scope="col">Order</th>
                            <th scope="col">Date</th>
                            <th scope="col">Total</th>
                            <th scope="col">Details</th>
                        </tr>
                    </thead>
                    <tbody>
                        @for(Order order : orders)
                            <tr>
                                @if(isAdmin)
                                    <td>${order.getUserId()}</td>
                                @endif
                                <td>#${order.getId()}</td>
                                <td>${order.getOrderDate().toString()}</td>
                                <td>$${order.getTotalAmount()}</td>
                                <td><a class="btn btn-sm btn-outline-primary" href="/orders/${order.getId()}">View order</a></td>
                            </tr>
                        @endfor
                    </tbody>
                </table>
            </div>
        @endif
      </main>
    `
)
