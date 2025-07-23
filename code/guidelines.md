# 🧩 How to Use TunifyDimens

## Access your responsive dimensions like this:

**With Helper:**
```kotlin
Modifier.padding(TunifyDimenHelper.current[16])
```

**Without Helper:**
```kotlin
val dimens = LocalTunifyDimens.current
Modifier.padding(dimens[16])
```