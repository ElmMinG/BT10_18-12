package vn.iotstar.bt10

data class Task(
    val id: Int = 0,
    val userId: Int, // Để biết công việc này của user nào
    val title: String,
    val description: String
)