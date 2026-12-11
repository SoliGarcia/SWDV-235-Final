@param cwi.edu.User user
@param java.util.List<cwi.edu.Order> orders
<!doctype html>
<html lang="en">
<head>
    <meta charset="utf-8">
    <title>Orders</title>
</head>
<body>
    <h1>Hi, ${user.getUsername()}</h1>
    <p><a href="/logout">Logout</a></p>

    <h2>Create an order</h2>
    <form action="/orders" method="post">
        <button>Create order</button>
    </form>

    <h2>Your orders</h2>
    @if(orders.isEmpty())
        <p>No orders yet.</p>
    @else
        <ul>
        @for(cwi.edu.Order order : orders)
            <li><a href="/orders/${order.getId()}">Order #${order.getId()}</a>
                - ${order.getOrderDate().toString()} - $${order.getTotalAmount()}</li>
        @endfor
        </ul>
    @endif
</body>
</html>
