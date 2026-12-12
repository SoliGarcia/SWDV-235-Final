@import java.util.List
@import cwi.edu.Order
@import cwi.edu.OrderItem
@import cwi.edu.User

@param Order order
@param User user
@param List<OrderItem> items
@param boolean isAdmin

@template.jte.layout(
    title = "Order #" + order.getId(),
    showLogout = true,
    content = @`
      <main>
        <h1>Order #${order.getId()}</h1>
        <p>${user.getUsername()} | <a href="/orders">All orders</a></p>

        <h2>Order details</h2>
        <dl class="row">
            @if(isAdmin)
                <dt class="col-sm-4">Customer ID</dt>
                <dd class="col-sm-8">${order.getUserId()}</dd>
            @endif
            <dt class="col-sm-4">Placed</dt>
            <dd class="col-sm-8">${order.getOrderDate().toString()}</dd>
            <dt class="col-sm-4">Total</dt>
            <dd class="col-sm-8">$${order.getTotalAmount()}</dd>
        </dl>

        <h2>Items</h2>
        @if(items.isEmpty())
            <p>No items yet.</p>
        @else
            <div class="table-responsive">
                <table class="table table-striped">
                    <thead>
                        <tr>
                            <th scope="col">Item</th>
                            <th scope="col">Price</th>
                            <th scope="col">Quantity</th>
                            <th scope="col">Total</th>
                            <th scope="col">Actions</th>
                        </tr>
                    </thead>
                    <tbody>
                        @for(OrderItem item : items)
                            <tr>
                                <td>
                                    ${item.getItemName()}
                                    @if(item.getItemDescription() != null)
                                        <p>${item.getItemDescription()}</p>
                                    @endif
                                </td>
                                <td>$${item.getItemPrice()}</td>
                                <td>${item.getQuantity()}</td>
                                <td>$${item.getTotal()}</td>
                                <td><button class="btn btn-sm btn-outline-danger" type="button" onclick="deleteItem(${item.getId()})">Delete</button></td>
                            </tr>
                        @endfor
                    </tbody>
                </table>
            </div>
        @endif

        <h2>Add an item</h2>
        <form action="/orders/${order.getId()}/items" method="post">
            <div class="mb-3">
                <label class="form-label" for="itemName">Item name</label>
                <input class="form-control" id="itemName" name="itemName" required maxlength="255">
            </div>
            <div class="mb-3">
                <label class="form-label" for="itemDescription">Description</label>
                <input class="form-control" id="itemDescription" name="itemDescription" maxlength="65535">
            </div>
            <div class="mb-3">
                <label class="form-label" for="itemPrice">Price</label>
                <input class="form-control" id="itemPrice" name="itemPrice" type="number" min="0.01" step="0.01" required>
            </div>
            <div class="mb-3">
                <label class="form-label" for="quantity">Quantity</label>
                <input class="form-control" id="quantity" name="quantity" type="number" min="1" max="4294967295" required>
            </div>
            <button class="btn btn-primary" type="submit">Add item</button>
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
      </main>
    `
)
