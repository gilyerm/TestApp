# ⚡ services/impl/rtdb

> Firebase Realtime Database implementations of the service interfaces.

These are not used by default. To use this backend instead of Firestore, create these classes in the `DatabaseService` constructor instead of the Firestore ones.

| Class | Implements | Path | Description |
|:------|:-----------|:-----|:------------|
| `BaseFirebaseService<T>` | `ICrudService<T>` | *(set by subclass)* | Generic base class with all CRUD operations; `update` uses `runTransaction` |
| `UserFirebaseServiceImpl` | `IUserService` | `users` | Adds login lookup and email-exists check using database queries |
| `FoodFirebaseServiceImpl` | `IFoodService` | `foods` | CRUD only |
| `CartFirebaseServiceImpl` | `ICartService` | `carts` | Adds `getUserCartList(uid)` — filters carts by owner |

## Adding a service for a new entity

```java
public class OrderFirebaseServiceImpl extends BaseFirebaseService<Order> implements IOrderService {
    public OrderFirebaseServiceImpl() {
        super("orders", Order.class);
    }
}
```

Then create it in the `DatabaseService` constructor. Subclasses can use `getTableReference()` to write their own queries.
