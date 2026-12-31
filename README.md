# Grocery Store E-Commerce API

A Spring Boot REST API that powers an online grocery store. The website front end lets shoppers browse products by category, search and filter, register and log in, manage a shopping cart, and edit their profile. This API handles all of that behind the scenes by talking to a MySQL database.

This project was built for my Year Up Capstone 3.

## What I Built

### Phase 1 - Categories (Required)
Implemented `CategoriesController` and `CategoryService`.

| Verb | URL | Who can use it |
|---|---|---|
| GET | `/categories` | Anyone |
| GET | `/categories/{id}` | Anyone |
| GET | `/categories/{id}/products` | Anyone |
| POST | `/categories` | Admin only |
| PUT | `/categories/{id}` | Admin only |
| DELETE | `/categories/{id}` | Admin only |

### Phase 2 - Bug Fixes (Required)
- **Bug 1 - Search left products out:** the search had an extra filter that removed every product not marked "featured". Removed it so search returns every matching product.
- **Bug 2 - Stock did not save:** the product update method copied every field except `stock`. Added the missing line so all fields update.
- Added `ProductServiceTest` with unit tests that prove both fixes.

### Phase 3 - Shopping Cart
Logged-in users have a cart that is saved in the database, so it is still there after they log out and back in.

| Verb | URL | What it does |
|---|---|---|
| GET | `/cart` | View the cart with full product details and totals |
| POST | `/cart/products/{id}` | Add a product (or add 1 to its quantity) |
| PUT | `/cart/products/{id}` | Change the quantity of a product already in the cart |
| DELETE | `/cart` | Empty the cart |

### Phase 4 - User Profile
| Verb | URL | What it does |
|---|---|---|
| GET | `/profile` | View the logged-in user's profile |
| PUT | `/profile` | Update the logged-in user's profile |

## Technologies
- Java 17, Spring Boot, Spring Data JPA, Spring Security with JWT
- MySQL
- Maven
- Insomnia for API testing
- JUnit for unit tests

## How to Run
1. Run `database/create_database_grocerystore.sql` in MySQL Workbench.
2. Open `capstone-api-starter` in IntelliJ.
3. In the run configuration for `ECommerceApplication`, add the environment variable `DB_PASSWORD` set to your MySQL password (this keeps your password out of the code).
4. Run `ECommerceApplication`. The API starts at `http://localhost:8080`.
5. Open the `capstone-client-grocerystore` folder in IntelliJ, open `index.html`, and click the green Run button. IntelliJ serves the site at `http://localhost:63342` (double-clicking the file does not work, because the browser blocks the page templates from loading).
6. To test the API, import `capstone-insomnia-collection.yaml` into Insomnia and run the **0 - Setup** requests first.

## Screenshots

### Home page (products loaded from the API)
![Home page](images/home.png)

### Shopping cart (GET /cart in Insomnia)
The same product was added twice, so its quantity is 2.

![Shopping cart](images/cart.png)

### Testing the categories endpoint in Insomnia
![Insomnia](images/insomnia.png)

## Interesting Code

Adding a product to the cart has to handle two cases: the product is new to the cart, or it is already there. Instead of always inserting a new row, the service first checks whether the user already has that product. If not, it inserts a row with a quantity of 1. If it does, it adds 1 to the existing quantity.

```java
public boolean addProduct(int userId, int productId)
{
    if (productService.getById(productId) == null)
        return false;

    CartItem existing = shoppingCartRepository.findByUserIdAndProductId(userId, productId);
    if (existing == null)
    {
        CartItem row = new CartItem();
        row.setUserId(userId);
        row.setProductId(productId);
        row.setQuantity(1);
        shoppingCartRepository.save(row);
    }
    else
    {
        existing.setQuantity(existing.getQuantity() + 1);
        shoppingCartRepository.save(existing);
    }

    return true;
}
```

## Future Versions
Features I would add next, in order of priority:
1. **Checkout** - turn the cart into an order with line items.
2. **Order history** - let users see their past orders.
3. **Product reviews and ratings.**
4. **Discount codes** - the cart already has a `discountPercent` field ready to use.
5. **Low-stock alerts** for admins.
