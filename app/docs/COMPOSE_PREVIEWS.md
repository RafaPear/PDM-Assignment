# Compose Previews Guide

## Why?

Instead of duplicating `@Preview` functions for **Light Mode**, **Dark Mode**, and **Dynamic Colors
** (Material You) across screens, we use a single setup:

1. **`@ThemePreviews`**: Generates Light Mode and Dark Mode system configurations.
2. **`DynamicColorProvider`**: Automatically tests both `dynamicColor = false` and
   `dynamicColor = true`.

This generates **4 theme previews** per screen automatically with no boilerplate.

---

## How to Use

Add `@ThemePreviews` and inject `@PreviewParameter(DynamicColorProvider::class)` in any screen
preview:

```kotlin
@ThemePreviews
@Composable
fun MyScreenPreview(
    @PreviewParameter(DynamicColorProvider::class) dynamicColor: Boolean
) {
    PDMAssignmentTheme(dynamicColor = dynamicColor) {
        MyScreen()
    }
}
```

---

## What Gets Rendered

| Preview Name           | System Theme | `dynamicColor` | Rendered Result                    |
|------------------------|--------------|----------------|------------------------------------|
| **Dark Mode [false]**  | Dark         | `false`        | Static Dark Theme                  |
| **Dark Mode [true]**   | Dark         | `true`         | Dynamic Dark Theme (Material You)  |
| **Light Mode [false]** | Light        | `false`        | Static Light Theme                 |
| **Light Mode [true]**  | Light        | `true`         | Dynamic Light Theme (Material You) |
