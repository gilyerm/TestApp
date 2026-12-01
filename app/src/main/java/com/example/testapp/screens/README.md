# 🖥️ screens

> Every UI screen of the app. Each screen is a folder with a **Fragment** (the View) and, if it has data or logic, a **ViewModel** (state and logic).

All fragments extend [`BaseFragment`](../core/) and are shown inside `MainActivity`. ViewModels extend [`BaseViewModel`](../core/), which gives them the `IDatabaseService` as `databaseService`.

## Screens

| Folder | Toolbar title | Back button | What it does | Services used |
|:-------|:--------------|:-----------:|:-------------|:--------------|
| `splash/` | — | ❌ | Waits 3 seconds, then opens Dashboard if logged in, otherwise Landing | — |
| `landing/` | Landing | ❌ | Buttons to Login or Register | — |
| `login/` | Login | ✅ | Validates input and logs in; saves the user locally and opens Dashboard | `getUserByEmailAndPassword` |
| `register/` | Register | ✅ | Validates input, checks the email is free, creates the user, opens Dashboard | `checkIfEmailExists`, `create` |
| `dashboard/` | Dashboard | ❌ | Home screen: Add Food, Add Cart, My Carts, Edit Profile; Admin card only for admins | user `getById` |
| `addfood/` | Add Food | ✅ | Create a food item with name, price, and photo (camera or gallery) | food `create` |
| `addcart/` | Add Cart | ✅ | Pick foods from a dropdown, name the cart, save it. Picked foods live in `AddCartViewModel.selectedFoods` | food `getAll`, cart `create` |
| `mycarts/` | My Carts | ✅ | The logged-in user's carts; tap to open details, button to add a cart | `getUserCartList` |
| `cartdetail/` | Cart Details | ✅ | Title, item count, total price, and items of one cart (`cart_id` argument) | cart `getById` |
| `userprofile/` | User Profile | ✅ | View/edit a profile, change the profile picture (tap it; own profile only, saved with "Update profile") and sign out. Opens the logged-in user, or another user for admins (`newInstance(userId)`) | user `getById`, `update` |
| `admin/` | Admin Dashboard | ✅ | Links to Users List, Food Items, All Carts | — |
| `userslist/` | Users List | ✅ | All users with a count; tap a user to open their profile | user `getAll` |
| `fooditems/` | Food Items | ✅ | All food items | food `getAll` |
| `allcarts/` | All Carts | ✅ | Every cart in the database; tap to open details | cart `getAll` |

## Pattern

A shortened version of the real [`userslist/`](userslist/) screen:

```java
// <Name>ViewModel
public class UsersListViewModel extends BaseViewModel {
    private final MutableLiveData<List<User>> users = new MutableLiveData<>();

    public LiveData<List<User>> getUsers() { return users; }

    public void loadUsers() {
        databaseService.getUserService().getAll(new ICrudService.DatabaseCallback<>() {
            @Override public void onCompleted(List<User> list) { users.postValue(list); }
            @Override public void onFailed(Exception e) { postError("Failed to load users"); }
        });
    }
}

// <Name>Fragment
public class UsersListFragment extends BaseFragment<UsersListViewModel> {
    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        viewModel = getViewModel(UsersListViewModel.class);   // field from BaseFragment
        viewModel.getUsers().observe(getViewLifecycleOwner(), new Observer<List<User>>() {
            @Override public void onChanged(List<User> users) { /* update UI */ }
        });
        viewModel.loadUsers();
    }

    @NonNull
    @Override
    protected String getTitle() { return "Users List"; }
}
```

## Screens without a ViewModel

A screen with no data or logic (only buttons that navigate) does not need a ViewModel. Use `BaseViewModel` as the generic and never call `getViewModel(...)`. See [`landing/`](landing/) and [`admin/`](admin/):

```java
public class LandingFragment extends BaseFragment<BaseViewModel> { ... }
```

In these screens the inherited `viewModel` field stays `null`, so never use it (`viewModel.something()` would throw a `NullPointerException`).

Do not call `getViewModel(BaseViewModel.class)`: `BaseViewModel` is abstract, so the app would crash.

## Rules

- **Fragments only show data.** Rendering and forwarding clicks only; database calls belong in the ViewModel.
- **Expose state as `LiveData`.** Keep `MutableLiveData` private; observe with `getViewLifecycleOwner()`.
- **Report errors with `postError("…")`** from the ViewModel. The fragment observes `viewModel.getError()`, shows the message and calls `viewModel.clearError()` so it appears only once. When a fragment must react to one specific error, compare it to a constant in the ViewModel (`RegisterViewModel.ERROR_REGISTER.equals(message)`), never to retyped text.
- **Navigate through `navigationHost`.** Never start Activities; use `navigateTo(...)` / `goBack()`.
- **Every fragment has a static `newInstance(...)` factory**; callers use it instead of `new`. Arguments go in a `Bundle` (`setArguments`) inside the factory, not constructor parameters.
- **Put code in the right lifecycle method.** See [FRAGMENT_LIFECYCLE.md](FRAGMENT_LIFECYCLE.md) for what goes in `onCreate`, `onCreateView`, `onViewCreated` and `onResume`.
- **One folder per screen.** Name files `<Name>Fragment` / `<Name>ViewModel`, layout `fragment_<name>.xml`.
