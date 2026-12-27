# Jetpack Compose Design System Specification Template

## 1. Token Definitions

### Color Tokens
```kotlin
data class ColorTokens(
    val primary: Color,
    val primaryContainer: Color,
    val onPrimary: Color,
    val surface: Color,
    val surfaceVariant: Color,
    val background: Color,
    val incomeGreen: Color,
    val expenseRed: Color
)
```

### Shape Tokens
```kotlin
data class ShapeTokens(
    val cardShape: Shape = RoundedCornerShape(26.dp),
    val buttonShape: Shape = CircleShape,
    val chipShape: Shape = CircleShape,
    val textFieldShape: Shape = RoundedCornerShape(22.dp),
    val bottomNavShape: Shape = CircleShape
)
```

## 2. Reusable Surface Specifications
- **Classic Surface**: `Card(shape = shape, colors = CardDefaults.cardColors(containerColor = surface), elevation = CardDefaults.cardElevation(2.dp))`
- **Glassmorphism Surface**: `GlassSurface(shape = shape, modifier = modifier) { ... }`
