data class Invoice(
    val id: String = "",
    val productName: String = "",
    val productImage: String = "",
    val quantity: Int = 1,
    val totalPrice: Float = 0.0f,
    val date: String = "",
    val location: String = "",
    val email: String = "",
    val paymentMethod: String = ""// جديد
)
