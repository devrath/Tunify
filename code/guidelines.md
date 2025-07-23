## 🧩 How to Use TunifyDimens

Access your responsive dimensions like this:

```kotlin
@Composable
fun ExampleCard() {
    Card(
        modifier = Modifier.padding(TunifyDimenHelper.current.spacing16)
    ) {
        Text("Hello Tunify")
    }
}
```