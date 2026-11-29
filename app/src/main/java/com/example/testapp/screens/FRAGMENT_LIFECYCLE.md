# Fragment lifecycle

What Android calls on a fragment, in which order, and what code belongs in each method. Examples come from the screens in this folder.

## Two lifecycles, not one

A fragment has **two** lifecycles:

- **The fragment object** lives from `onAttach` to `onDetach`.
- **Its view** lives from `onCreateView` to `onDestroyView`, and can be destroyed and rebuilt **many times** while the fragment object stays alive.

When does the view die but the fragment survive? When you navigate forward with `navigateTo(..., true)`. The old screen goes on the back stack: its view is destroyed to save memory, but the fragment object (and its fields and ViewModel) is kept. Pressing back rebuilds the view by calling `onCreateView` → `onViewCreated` again on the **same** object.

That is the single most important rule below: **things that belong to the fragment go in `onCreate`; things that belong to the view go in `onCreateView` / `onViewCreated`.**

## Order of calls

```mermaid
flowchart TD
    A[onAttach] --> B[onCreate]
    B --> C[onCreateView]
    C --> D[onViewCreated]
    D --> E[onStart]
    E --> F[onResume]
    F -->|screen visible| G[onPause]
    G --> H[onStop]
    H --> I[onDestroyView]
    I -->|back pressed: view rebuilt,<br>same fragment object| C
    I --> J[onDestroy]
    J --> K[onDetach]
```

| Method | Called when | Runs per fragment | Put here |
|---|---|---|---|
| `onAttach(Context)` | Fragment is added to the Activity | once | Get things from the Activity. `BaseFragment` stores `navigationHost` here. |
| `onCreate(Bundle)` | Fragment object is created | once | Things that live as long as the fragment: `registerForActivityResult` / `ImagePicker`, reading `getArguments()` into fields. **No views exist yet.** |
| `onCreateView(...)` | View must be built | every time the view is (re)built | Inflate the layout and return it. Nothing else is required. |
| `onViewCreated(View, Bundle)` | Right after `onCreateView` | every time the view is (re)built | Everything about the view: `findViewById`, adapters, click listeners, `getViewModel(...)`, LiveData observers with `getViewLifecycleOwner()`, first data load. |
| `onStart` / `onResume` | Screen becomes visible / interactive | every time the screen is shown | Refresh data that may have changed elsewhere. `BaseFragment` sets the toolbar title and back button here. |
| `onPause` / `onStop` | Screen leaves the foreground | every time | Pause things started in `onStart`/`onResume` (rarely needed in this app). |
| `onDestroyView` | View is destroyed (fragment may survive) | every time | Clear references to views if you stored them in fields and they hold a lot of memory. |
| `onDestroy` | Fragment object is destroyed | once | Release things created in `onCreate`. |
| `onDetach` | Fragment is removed from the Activity | once | `BaseFragment` clears `navigationHost` here. |

## What to put where

### `onCreate`: once per fragment object

```java
@Override
public void onCreate(@Nullable Bundle savedInstanceState) {
    super.onCreate(savedInstanceState);
    imagePicker = new ImagePicker(this, new Supplier<ImageView>() {
        @Override
        public ImageView get() {
            return foodImageView; // looked up when the image arrives, not now
        }
    }, ...);
}
```

`ImagePicker` calls `registerForActivityResult`, which Android requires **during creation**:

- In `onCreateView` it would run again on every back-press, registering new launchers each time.
- Registering after the fragment reaches the `CREATED` state throws `IllegalStateException`.
- If Android kills the app while the camera/gallery is open, the result is only delivered to launchers registered during creation.

The `Supplier<ImageView>` exists because the `ImageView` does not exist yet in `onCreate`; the picker asks for the *current* view only when a picture comes back. See [`addfood/`](addfood/) and [`userprofile/`](userprofile/).

### `onCreateView`: inflate the layout

```java
@Override
public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
    return inflater.inflate(R.layout.fragment_login, container, false);
}
```

Always pass `false` as the last argument: the `FragmentManager` adds the view to the container itself.

### `onViewCreated`: wire up the view

```java
@Override
public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
    super.onViewCreated(view, savedInstanceState);
    viewModel = getViewModel(LoginViewModel.class);

    etEmail = view.findViewById(R.id.et_login_email);
    btnLogin = view.findViewById(R.id.btn_login_login);
    btnLogin.setOnClickListener(...);

    viewModel.getLoginSuccess().observe(getViewLifecycleOwner(), ...);
}
```

- **`findViewById`, adapters, click listeners:** the view is new every time, so they must be set up again every time.
- **`getViewModel(...)`:** safe to call every time. It returns the **same** ViewModel after a back-press or rotation, so loaded data survives.
- **Observers use `getViewLifecycleOwner()`, never `this`.** With `this`, the observer lives as long as the fragment; after one back-press there would be two observers updating a dead view and a live one. `getViewLifecycleOwner()` removes the observer when the view is destroyed.

Some screens here (for example [`addcart/`](addcart/), [`userprofile/`](userprofile/)) find views and add listeners inside `onCreateView` before returning the view. That also works, because it runs on every rebuild too; `onViewCreated` is just the clearer place.

### `onResume`: every time the screen is shown

```java
@Override
public void onResume() {
    super.onResume();
    viewModel.loadUsers(); // a user may have been edited on another screen
}
```

[`userslist/`](userslist/) reloads here so the list is fresh after you come back from editing a profile. Load in `onViewCreated` instead when the data cannot change while you are away.

## Common mistakes

| Mistake | What goes wrong | Fix |
|---|---|---|
| `registerForActivityResult` / `new ImagePicker(...)` in `onCreateView` | Duplicate launchers on every back-press, possible `IllegalStateException`, lost results | Move it to `onCreate` |
| `observe(this, ...)` in a fragment | Observers pile up, updates hit destroyed views | `observe(getViewLifecycleOwner(), ...)` |
| Touching views in `onCreate` | `NullPointerException`: the view does not exist yet | Do it in `onViewCreated` |
| Using `navigationHost` after `onDetach` (for example in a late database callback) | `NullPointerException`: `BaseFragment` cleared it | Let the ViewModel post the result to `LiveData`; the observer is removed with the view |
| `requireContext()` in a callback that arrives after the user left | `IllegalStateException: Fragment not attached to a context` | Same: go through `LiveData` observed with `getViewLifecycleOwner()` |
| Passing data through the constructor | Lost when Android recreates the fragment | Use `newInstance(...)` with `setArguments(Bundle)` |

## Method order in a fragment file

Every fragment in this folder lists its members in the same order:

1. Constants (`ARG_*`), then a blank line, then fields
2. `newInstance(...)` factory
3. Fragment lifecycle methods, in call order: `onCreate` → `onCreateView` → `onViewCreated` → `onResume`
4. `BaseFragment` overrides: `getTitle` → `shouldShowBackButton`
5. Private helpers
