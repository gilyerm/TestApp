# 📦 models

> Data classes for the main entities of the app. These are the objects stored in the database.

| Class | Fields | Notes |
|:------|:-------|:------|
| `User` | `id`, `email`, `password`, `firstName`, `lastName`, `phone`, `isAdmin`, `imageBase64` (profile picture, may be `null`) | `getFullName()` joins first and last name |
| `Food` | `id`, `name`, `price`, `imageBase64` | Copy constructor `Food(Food other)`; image is a base64 string |
| `Cart` | `id`, `title`, `foodAmounts` (`Map<String, Integer>`, food ID → amount), `uid` (owner's user ID) | `addFood`, `addFoods`, `removeFood`, `getItemCount()` (not saved); load the foods with `getFoodService().getByIds(cart.getFoodAmounts().keySet(), …)` |
| `Identifiable` | — | Interface with `getId()`; required by the generic `ICrudService<T>` |

## Rules for database entities

`User`, `Food`, and `Cart` all:

- implement `Identifiable` (so the CRUD services can find them by ID) and `Serializable`;
- have a **public no-argument constructor** and getters/setters — Firebase needs these to convert documents to objects;
- override `equals` / `hashCode` / `toString`. **`equals` compares only the ID**, so an edited copy of an object is still "equal" to the original;
- keep the image out of `toString` (base64 is too long to log).

**Every public `getX()` is saved as a field.** Firebase serializes getters, so `User.getFullName()` is also stored as `fullName` (`Cart.getItemCount()` is `@Exclude`d). Annotate a computed getter with `@Exclude` if it should not be stored:

```java
import com.google.firebase.firestore.Exclude; // Firestore's annotation; Realtime Database has its own (com.google.firebase.database.Exclude)

@Exclude
public int getItemCount() { ... } // computed from foodAmounts, so not saved
```

`@Exclude` works both ways: the value is not written on save and not read on load.

Follow the same rules when adding a new entity.
