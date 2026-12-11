@param cwi.edu.Order order
@param cwi.edu.User user
@param java.util.List<cwi.edu.OrderItem> items
<!doctype html>
<html lang="en">
<head>
    <meta charset="utf-8">
    <title>Order #${order.getId()}</title>
</head>
<body>
    <h1>Order #${order.getId()}</h1>
    <p>${user.getUsername()} | <a href="/orders">All orders</a></p>
    <p>Placed ${order.getOrderDate().toString()} | Total: $${order.getTotalAmount()}</p>

    <h2>Items</h2>
    @if(items.isEmpty())
        <p>No items yet.</p>
    @else
        <ul>
        @for(cwi.edu.OrderItem item : items)
            <li>${item.getItemName()} (x${item.getQuantity()}) - $${item.getItemPrice()} each,
                $${item.getTotal()} total
                @if(item.getItemDescription() != null)
                    <p>${item.getItemDescription()}</p>
                @endif
                <button onclick="deleteItem(${item.getId()})">Delete</button>
            </li>
        @endfor
        </ul>
    @endif

    <h2>Add an item</h2>
    <form action="/orders/${order.getId()}/items" method="post">
        <input name="itemName" placeholder="Item name" required maxlength="255">
        <input name="itemDescription" placeholder="Description" maxlength="65535">
        <input name="itemPrice" type="number" min="0.01" step="0.01" placeholder="Price" required>
        <input name="quantity" type="number" min="1" max="4294967295" required>
        <button>Add</button>
    </form>

    <script>
        async function deleteItem(id) {
            try {
                const response = await fetch("/orders/items/" + id, { method: "DELETE" });
                if (response.redirected) location.href = response.url;
                else if (!response.ok) alert(await response.text());
            } catch (error) {
                alert("Could not delete the item.");
            }
        }
    </script>
</body>
</html>
