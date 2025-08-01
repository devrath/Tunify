# 🧩 How to Use TunifyDimens

## Access your responsive dimensions like this:

```kotlin
Modifier.padding(TunifyDimenHelper.current.spacing16)
```


## Using the typeface

```kotlin
Text("Welcome", style = MaterialTheme.typography.displayLarge)
```

| Role             | You Have | Font Weight | Size | Comment |
| ---------------- | -------- | ----------- | ---- | ------- |
| `displayLarge`   | ✅        | Bold        | 57sp | Good    |
| `displayMedium`  | ✅        | Bold        | 45sp | Good    |
| `displaySmall`   | ✅        | Bold        | 36sp | Good    |
| `headlineLarge`  | ✅        | SemiBold    | 32sp | Good    |
| `headlineMedium` | ✅        | Medium      | 28sp | Good    |
| `headlineSmall`  | ✅        | Medium      | 24sp | Good    |
| `titleLarge`     | ✅        | Medium      | 22sp | Good    |
| `titleMedium`    | ✅        | Medium      | 16sp | Good    |
| `titleSmall`     | ✅        | Medium      | 14sp | Good    |
| `bodyLarge`      | ✅        | Normal      | 16sp | Good    |
| `bodyMedium`     | ✅        | Normal      | 14sp | Good    |
| `bodySmall`      | ✅        | Normal      | 12sp | Good    |
| `labelLarge`     | ✅        | Medium      | 14sp | Good    |
| `labelMedium`    | ✅        | Medium      | 12sp | Good    |
| `labelSmall`     | ✅        | Medium      | 11sp | Good    |

## Using the logger 

```kotlin
class GetUserUseCase @Inject constructor(
    private val logger: Logger
) {
    operator fun invoke(userId: String) {
        logger.d("Running GetUserUseCase for $userId")
    }
}
```